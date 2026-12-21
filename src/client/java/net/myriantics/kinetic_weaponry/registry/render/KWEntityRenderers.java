package net.myriantics.kinetic_weaponry.registry.render;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.myriantics.kinetic_weaponry.KWCommon;
import net.myriantics.kinetic_weaponry.item.ammo.CrossbowBoltItem;
import net.myriantics.kinetic_weaponry.registry.entity.KWEntityTypes;
import net.myriantics.kinetic_weaponry.render.CrossbowBoltRenderer;
import net.myriantics.kinetic_weaponry.render.PrimedKineticDetonatorRenderer;

public class KWEntityRenderers {

    static {
        register(KWEntityTypes.BLAZING_BOLT.value(), CrossbowBoltRenderer::new);
        register(KWEntityTypes.BREEZY_BOLT.value(), CrossbowBoltRenderer::new);
        register(KWEntityTypes.BAIT_BOLT.value(), CrossbowBoltRenderer::new);
        register(KWEntityTypes.ABYSSAL_BOLT.value(), CrossbowBoltRenderer::new);
        register(KWEntityTypes.ZAP_BOLT.value(), CrossbowBoltRenderer::new);
        register(KWEntityTypes.KINETIC_CHARGING_BUS_MINECART.value(), (context) -> new MinecartRenderer<>(context, ModelLayers.MINECART));
        register(KWEntityTypes.CREATIVE_KINETIC_CHARGING_BUS_MINECART.value(), (context) -> new MinecartRenderer<>(context, ModelLayers.MINECART));
        register(KWEntityTypes.KINETIC_IMPACT_HANDLER.value(), NoopRenderer::new);
        register(KWEntityTypes.PRIMED_KINETIC_DETONATOR.value(), PrimedKineticDetonatorRenderer::new);
    }

    private static <T extends Entity> void register(EntityType<T> type, EntityRendererProvider<T> rendererFactory) {
        EntityRendererRegistry.register(type, rendererFactory);
    }

    public static void init() {
        KWCommon.LOGGER.info("Registered Kinetic Weaponry's Entity Renderers!");
    }
}
