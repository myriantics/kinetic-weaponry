package net.myriantics.kinetic_weaponry.block.absorption_capacitor;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.block.SimpleKineticBlock;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.impact.KineticImpactListener;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.impact.MeleeKineticImpactResult;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.storage.KineticChargeSidedTransferContext;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.storage.KineticChargeStorage;
import net.myriantics.kinetic_weaponry.registry.block.KWBlockStateProperties;
import net.myriantics.kinetic_weaponry.tag.KWEntityTypeTags;
import org.jetbrains.annotations.Nullable;

public class KineticAbsorptionCapacitorBlock extends Block implements SimpleKineticBlock, KineticImpactListener {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty CHARGED = KWBlockStateProperties.CHARGED;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final int MAX_CHARGES = 1;
    public static final int TRANSFER_DELAY = 2;

    public KineticAbsorptionCapacitorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(CHARGED, false)
                .setValue(POWERED, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CHARGED, POWERED);
    }

    @Override
    public void setCharge(Level level, BlockPos pos, BlockState state, long amount) {
        if (amount > 0 && !this.isCharged(state) && level instanceof ServerLevel serverLevel) {
            this.transferOrStoreCharge(serverLevel, pos, state, null);
        }
    }

    @Override
    public long getCharge(Level level, BlockPos pos, BlockState state) {
        return state.getValue(CHARGED) ? 1 : 0;
    }

    @Override
    public long getMaxCharge(Level level, BlockPos pos, BlockState state) {
        return MAX_CHARGES;
    }

    @Override
    public boolean allowsInsertion(Level level, BlockPos pos, BlockState state, KineticChargeSidedTransferContext context) {
        return context.getImpactedFace() == state.getValue(FACING);
    }

    @Override
    public boolean allowsExtraction(Level level, BlockPos pos, BlockState state, KineticChargeSidedTransferContext context) {
        return context.getImpactedFace() == state.getValue(FACING).getOpposite();
    }

    @Override
    public MeleeKineticImpactResult onMeleeKineticImpact(Level level, BlockPos pos, BlockState state, Player player, ItemStack weaponStack, Direction impactedFace, DamageSource damageSource, float impactDamage) {
        if (impactDamage > 0 && level instanceof ServerLevel serverLevel) {
           return MeleeKineticImpactResult.of(this.transferOrStoreCharge(serverLevel, pos, state, player));
        }

        return MeleeKineticImpactResult.of(!this.isCharged(state));
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (level instanceof ServerLevel serverLevel && hit.getDirection() == state.getValue(FACING) && projectile.getType().is(KWEntityTypeTags.KINETIC_ABSORPTION_CAPACITOR_CHARGING_PROJECTILES)) {
            this.transferOrStoreCharge(serverLevel, hit.getBlockPos(), state, projectile.getOwner());
        }
    }

    @Override
    public void onKineticImpact(Level level, BlockPos pos, BlockState state, float impactDamage, KineticChargeSidedTransferContext context) {
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(CHARGED) ? 15 : 0;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        boolean hasNeighborSignal = level.hasNeighborSignal(pos);
        if (hasNeighborSignal != state.getValue(POWERED)) {
            level.setBlockAndUpdate(pos, state.setValue(POWERED, hasNeighborSignal));

            if (hasNeighborSignal) {
                level.scheduleTick(pos, this, TRANSFER_DELAY);
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (this.isCharged(state) && this.transferCharge(level, pos, state, null, 1) == 1) {
            this.setCharged(level, pos, state, false);
        }
    }

    protected boolean isCharged(BlockState state) {
        return state.getValue(CHARGED);
    }

    protected boolean transferOrStoreCharge(ServerLevel level, BlockPos pos, BlockState state, @Nullable Entity source) {
        // if we're powered, transfer charge immediately. otherwise save it for later.
        if (state.getValue(POWERED)) {
            if (state.getValue(CHARGED)) {
                switch ((int) this.transferCharge(level, pos, state, source, 2)) {
                    case 1 -> {
                        level.updateNeighbourForOutputSignal(pos, this);
                        return true;
                    }
                    case 2 -> {
                        this.setCharged(level, pos, state, false);
                        return true;
                    }
                }
            } else if (this.transferCharge(level, pos, state, source, 1) == 1) {
                this.setCharged(level, pos, state, false);
                return true;
            }
        } else if (this.isCharged(state)) {
            // if capacitor isn't powered, it being charged blocks further actions
            return false;
        }

        this.setCharged(level, pos, state, true);
        return true;
    }

    protected void setCharged(Level level, BlockPos pos, BlockState state, boolean charged) {
        if (state.getValue(CHARGED) == charged) {
            return;
        }
        level.updateNeighbourForOutputSignal(pos, this);
        level.setBlockAndUpdate(pos, state.setValue(CHARGED, charged));
    }

    protected long transferCharge(ServerLevel level, BlockPos pos, BlockState state, @Nullable Entity source, int amount) {
        Direction exportDirection = state.getValue(FACING).getOpposite();
        KineticChargeSidedTransferContext context = KineticChargeSidedTransferContext.of(exportDirection.getOpposite(), source);
        BlockPos transferTargetPos = pos.relative(exportDirection);
        @Nullable KineticChargeStorage storage = KineticChargeStorage.SIDED.find(level, transferTargetPos, context);
        if (storage == null) {
            return 0;
        }

        try (Transaction tx = Transaction.openOuter()) {
            long inserted = storage.insert(amount, tx);
            if (inserted > 0) {
                tx.commit();
                return inserted;
            } else {
                tx.abort();
                return 0;
            }
        }
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }
}
