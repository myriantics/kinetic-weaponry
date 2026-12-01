package net.myriantics.kinetic_weaponry.block.trial_weave;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.myriantics.kinetic_weaponry.KWUtil;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.impact.KineticImpactListener;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.storage.KineticChargeSidedTransferContext;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.storage.KineticChargeStorage;
import net.myriantics.kinetic_weaponry.registry.block.KWBlockStateProperties;
import org.jetbrains.annotations.Nullable;

public class TrialWeaveBlock extends Block implements KineticImpactListener {

    public static final EnumProperty<TrialWeaveState> STATE = KWBlockStateProperties.TRIAL_WEAVE_STATE;

    public TrialWeaveBlock(Properties properties) {
        super(properties);

        this.registerDefaultState(getStateDefinition().any()
                .setValue(STATE, TrialWeaveState.INERT)
        );

        this.registerStorage();
    }

    protected void registerStorage() {
        KineticChargeStorage.SIDED.registerForBlocks(
                (level, pos, state, blockEntity, context) -> context.getImpactedFace() == null ? null : new KineticChargeStorage() {

                    private ConductionRaycast[] conductionRaycasts = null;
                    private boolean initialized;

                    @Override
                    public boolean supportsExtraction() {
                        return false;
                    }

                    @Override
                    public long extract(long maxAmount, TransactionContext tx) {
                        return 0;
                    }

                    @Override
                    public long insert(long maxAmount, TransactionContext tx) {
                        if (!this.initialized) {
                            tx.addOuterCloseCallback(this::onFinalCommit);
                            this.initialized = true;
                        }
                        this.conductionRaycasts = TrialWeaveBlock.this.gatherConductionRaycasts(level, pos, context.getImpactedFace(), context.getSource());
                        final long inserted = TrialWeaveBlock.this.distributeChargeToConductedStorages(maxAmount, this.conductionRaycasts, tx);
                        return maxAmount - inserted;
                    }

                    private void onFinalCommit(TransactionContext.Result result) {
                        if (result.wasCommitted() && this.conductionRaycasts != null) {
                            TrialWeaveBlock.this.triggerWeavesForConductionInstance(level, pos, state, context.getImpactedFace(), this.conductionRaycasts);
                        }
                    }
                },
                this
        );
    }

    protected int getCooldownTicks() {
        return 8;
    }

    protected int getTransmissionRange() {
        return 8;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STATE);
    }

    @Override
    public void onKineticImpact(Level level, BlockPos pos, BlockState state, float impactDamage, KineticChargeSidedTransferContext context) {
        Direction impactedFace = context.getImpactedFace();
        if (!state.getValue(STATE).isActive() && impactedFace != null && impactDamage > 0) {
            ConductionRaycast[] raycasts = this.gatherConductionRaycasts(level, pos, context.getImpactedFace(), context.getSource());
            this.triggerWeavesForConductionInstance(level, pos, state, context.getImpactedFace(), raycasts);
            try (Transaction tx = Transaction.openOuter()) {
                this.distributeChargeToConductedStorages((long) impactDamage, raycasts, tx);
                tx.commit();
            }
        }
    }

    protected long distributeChargeToConductedStorages(long inboundCharge, ConductionRaycast[] raycasts, TransactionContext tx) {
        long totalInserted = 0;
        for (ConductionRaycast raycast : raycasts) {
            if (raycast.endStorage != null) {
                try (Transaction inner = Transaction.openNested(tx)) {
                    totalInserted += raycast.endStorage.insert(inboundCharge - totalInserted, inner);
                    inner.commit();
                }
            }

            if (totalInserted == inboundCharge) {
                break;
            }
        }

        return totalInserted;
    }

    protected void triggerWeavesForConductionInstance(Level level, BlockPos pos, BlockState state, Direction impactedFace, ConductionRaycast[] raycasts) {
        level.setBlockAndUpdate(pos, state.setValue(STATE, TrialWeaveState.getEmitting(impactedFace)));
        this.scheduleCooldownFinishTick(level, pos, this);

        for (ConductionRaycast raycast : raycasts) {
            for (@Nullable BlockInWorld block : raycast.weaves) {
                if (block == null) {
                    break;
                }

                level.setBlockAndUpdate(block.getPos(), block.getState().setValue(STATE, TrialWeaveState.getConducting(raycast.direction)));
                this.scheduleCooldownFinishTick(level, block.getPos(), block.getState().getBlock());
            }
        }
    }

    protected ConductionRaycast[] gatherConductionRaycasts(Level level, BlockPos originPos, Direction impactedFace, Entity source) {
        ConductionRaycast[] raycasts = new ConductionRaycast[5];
        Direction[] conductionOrderingArray = this.createConductionOrderingArray(impactedFace, level.getRandom());

        for (int i = 0; i < conductionOrderingArray.length; i++) {
            Direction selectedConductionDirection = conductionOrderingArray[i];

            BlockInWorld[] rayAffectedWeaves = new BlockInWorld[this.getTransmissionRange()];
            KineticChargeStorage targetStorage = null;

            for (int j = 1; j <= rayAffectedWeaves.length; j++) {
                BlockInWorld targetBlock = new BlockInWorld(level, originPos.relative(selectedConductionDirection, j), false);
                BlockState targetState = targetBlock.getState();

                // don't cascade kinetic charge transfers to other trial weave blocks because that causes recursive fuckery
                if (targetState.getBlock() instanceof TrialWeaveBlock trialWeaveBlock) {
                    if (trialWeaveBlock.canConductKineticCharge(targetState)) {
                        rayAffectedWeaves[j - 1] = targetBlock;
                        continue;
                    } else {
                        break;
                    }
                }

                targetStorage = KineticChargeStorage.SIDED.find(level, targetBlock.getPos(), targetState, targetBlock.getEntity(), KineticChargeSidedTransferContext.of(selectedConductionDirection.getOpposite(), source));
                break;
            }

            raycasts[i] = new ConductionRaycast(selectedConductionDirection, targetStorage, rayAffectedWeaves);
        }

        return raycasts;
    }

    // Prioritize opposite of origin direction, then iterate randomly through other directions
    protected Direction[] createConductionOrderingArray(Direction originDir, RandomSource random) {
        Direction[] directions = new Direction[5];
        directions[0] = originDir.getOpposite();
        int beginIndex = originDir.get3DDataValue() + (2 - originDir.get3DDataValue() % 2);
        for (int i = 0; i < 4; i++) {
            directions[i + 1] = Direction.from3DDataValue(beginIndex + i);
        }
        return KWUtil.shuffleArray(directions, random, 1, directions.length);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlockAndUpdate(pos, state.setValue(STATE, TrialWeaveState.INERT));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !oldState.is(this) && state.getValue(STATE).isActive() && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            if (movedByPiston) {
                level.setBlockAndUpdate(pos, state.setValue(STATE, TrialWeaveState.INERT));
            } else {
                this.scheduleCooldownFinishTick(level, pos, this);
            }
        }
    }

    protected void scheduleCooldownFinishTick(Level level, BlockPos pos, Block block) {
        level.scheduleTick(pos, block, this.getCooldownTicks());
    }

    protected boolean canConductKineticCharge(BlockState state) {
        return !state.getValue(STATE).isActive();
    }

    protected record ConductionInstance(KineticChargeStorage[] storages, BlockState[][] weavesToTrigger) {
    }

    protected record ConductionRaycast(Direction direction, @Nullable KineticChargeStorage endStorage, BlockInWorld[] weaves) {
    }
}
