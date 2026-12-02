package net.myriantics.kinetic_weaponry.registry.block;

import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.myriantics.kinetic_weaponry.block.absorption_capacitor.KineticAbsorptionCapacitorBlock;
import net.myriantics.kinetic_weaponry.block.charging_bus.KineticChargingBusBlock;
import net.myriantics.kinetic_weaponry.block.charging_bus.KineticChargingBusShape;
import net.myriantics.kinetic_weaponry.block.connecting_bar.ConnectingBarOrientation;
import net.myriantics.kinetic_weaponry.block.retention_module.headgear.KineticRetentionHeadgearBlock;
import net.myriantics.kinetic_weaponry.block.retention_module.backtank.KineticRetentionBacktankBlock;
import net.myriantics.kinetic_weaponry.block.trial_weave.TrialWeaveState;

public abstract class KWBlockStateProperties {
    public static final IntegerProperty LESSER_KINETIC_RETENTION_MODULE_KINETIC_CHARGE = createKineticCharge(
            0,
            KineticRetentionHeadgearBlock.MAX_CHARGES
    );
    public static final IntegerProperty STANDARD_KINETIC_RETENTION_MODULE_KINETIC_CHARGE = createKineticCharge(
            0,
            KineticRetentionBacktankBlock.MAX_CHARGES
    );
    public static final IntegerProperty KINETIC_CHARGING_BUS_KINETIC_CHARGE = createKineticCharge(
            0,
            KineticChargingBusBlock.MAX_CHARGES
    );
    public static final BooleanProperty CHARGED = BooleanProperty.create("charged");
    public static final EnumProperty<KineticChargingBusShape> KINETIC_CHARGING_BUS_SHAPE = EnumProperty.create("shape", KineticChargingBusShape.class);
    public static final EnumProperty<TrialWeaveState> TRIAL_WEAVE_STATE = EnumProperty.create(
            "state",
            TrialWeaveState.class
    );
    public static final EnumProperty<ConnectingBarOrientation> CONNECTING_BAR_ORIENTATION = EnumProperty.create("orientation", ConnectingBarOrientation.class);
    public static final BooleanProperty COOLDOWN = BooleanProperty.create("cooldown");
    public static final EnumProperty<RailShape> HORIZONTAL_STRAIGHT_RAIL_SHAPE = EnumProperty.create(
            "shape",
            RailShape.class,
            railShape -> !railShape.isAscending() && railShape != RailShape.NORTH_EAST && railShape != RailShape.SOUTH_EAST && railShape != RailShape.NORTH_WEST && railShape != RailShape.SOUTH_WEST
    );

    private static IntegerProperty createKineticCharge(int min, int max) {
        return IntegerProperty.create("kinetic_charge", min, max);
    }
}
