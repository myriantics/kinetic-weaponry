package net.myriantics.kinetic_weaponry.registry.misc;

import net.myriantics.kinetic_weaponry.KWCommon;

public abstract class KWNbtIds {
    public static final String KINETIC_CHARGE = of("kinetic_charge");
    public static final String RAYCAST_TICKS = of("raycast_ticks");
    public static final String MAX_KINETIC_CHARGE = of("max_kinetic_charge");
    public static final String ACTIVE = of("active");
    public static final String LAST_TRIGGERED_POS = of("last_triggered_pos");
    public static final String BREACH_SCALAR = of("breach_scalar");
    public static final String EXPLOSION_POWER = of("explosion_power");
    public static final String DIRECTION = of("direction");
    public static final String PIERCED_ENTITY_UUIDS_WITH_EXPIRIES = of("pierced_entity_uuids_with_expiries");
    public static final String NEXT_ALLOWED_STRIKE_TIMESTAMP = of("next_allowed_strike_timestamp");
    public static final String HAS_DEALT_TRUE_DAMAGE = of("has_dealth_true_damage");
    public static final String LAST_HURT_ENTITY_UUID = of("last_hurt_entity_uuid");

    private static String of(String name) {
        return KWCommon.locate(name).toString();
    }
}
