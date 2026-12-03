package net.myriantics.kinetic_weaponry.block.absorption_capacitor;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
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
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.impact.KineticImpactListener;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.impact.MeleeKineticImpactResult;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.storage.KineticChargeSidedTransferContext;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.storage.KineticChargeStorage;
import net.myriantics.kinetic_weaponry.mechanics.projectile_absorption.ProjectileAbsorber;
import net.myriantics.kinetic_weaponry.registry.advancement.KWAdvancementTriggers;
import net.myriantics.kinetic_weaponry.registry.block.KWBlockStateProperties;
import net.myriantics.kinetic_weaponry.tag.KWEntityTypeTags;
import org.jetbrains.annotations.Nullable;

public class KineticAbsorptionCapacitorBlock extends Block implements ProjectileAbsorber {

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

    protected boolean mayInputFromSide(BlockState state, Direction side) {
        return side == state.getValue(FACING);
    }

    // Fallback logic for projectiles that implement different logic to what we injected into
    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        BlockPos pos = hit.getBlockPos();
        if (level instanceof ServerLevel serverLevel && this.mayInputFromSide(state, hit.getDirection())) {
            this.absorbProjectile(serverLevel, state, pos, projectile);
        }
    }

    @Override
    public boolean tryAbsorbProjectile(ServerLevel level, BlockState state, BlockPos pos, Projectile projectile, BlockHitResult hitResult) {
        if (!this.mayInputFromSide(state, hitResult.getDirection())) {
            return false;
        }

        return this.absorbProjectile(level, state, pos, projectile);
    }

    public boolean absorbProjectile(ServerLevel level, BlockState state, BlockPos pos, Projectile projectile) {
        if (!projectile.getType().is(KWEntityTypeTags.KINETIC_ABSORPTION_CAPACITOR_CHARGING_PROJECTILES)) {
            return false;
        }

        TransferOrChargeResult result = this.transferOrStoreCharge(level, pos, state, projectile.getOwner());

        if (projectile.getOwner() instanceof ServerPlayer player) {
            KWAdvancementTriggers.triggerKineticAbsorptionCapacitorProjectileHit(
                    level,
                    player,
                    projectile,
                    pos,
                    result
            );
        }
        if (result.isSuccess()) {
            projectile.discard();
        }

        return result.isSuccess();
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

    protected TransferOrChargeResult transferOrStoreCharge(ServerLevel level, BlockPos pos, BlockState state, @Nullable Entity source) {
        // if we're powered, transfer charge immediately. otherwise save it for later.
        if (state.getValue(POWERED)) {
            if (state.getValue(CHARGED)) {
                switch ((int) this.transferCharge(level, pos, state, source, 2)) {
                    case 1 -> {
                        level.updateNeighbourForOutputSignal(pos, this);
                        return TransferOrChargeResult.TRANSFER; // we only transferred 1 - transferred over stored charge
                    }
                    case 2 -> {
                        this.setCharged(level, pos, state, false);
                        return TransferOrChargeResult.STACK_TRANSFER; // transferred both in a stack transfer
                    }
                    default -> {
                        level.updateNeighbourForOutputSignal(pos, this);
                        return TransferOrChargeResult.FAIL; // failed to transfer over stored charge - no change, fail
                    }
                }
            } else if (this.transferCharge(level, pos, state, source, 1) == 1) {
                level.updateNeighbourForOutputSignal(pos, this);
                return TransferOrChargeResult.TRANSFER; // transferred 1 through self - transfer
            }
        } else if (this.isCharged(state)) {
            // if capacitor isn't powered, it being charged blocks further actions
            return TransferOrChargeResult.FAIL;
        }

        this.setCharged(level, pos, state, true);
        return TransferOrChargeResult.CHARGE; // as a fallback, save charge for later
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

    public enum TransferOrChargeResult implements StringRepresentable {
        FAIL("fail"),
        CHARGE("charge"),
        TRANSFER("transfer"),
        STACK_TRANSFER("stack_transfer");

        public boolean isSuccess() {
            return this != FAIL;
        }

        public boolean isTransfer() {
            return this == TRANSFER || this == STACK_TRANSFER;
        }

        public boolean isCharge() {
            return this == CHARGE;
        }

        public static final Codec<TransferOrChargeResult> CODEC = StringRepresentable.fromEnum(TransferOrChargeResult::values);

        private final String serializedName;

        TransferOrChargeResult(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }
    }
}
