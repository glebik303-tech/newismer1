package dev.titanrift;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.titanrift.RiftMobs.CrystalGolem;
import dev.titanrift.RiftMobs.RiftStalker;
import dev.titanrift.RiftMobs.VoidWisp;
import net.minecraft.client.model.GhastModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client-only renderers. Re-uses vanilla models with custom textures (no custom model code needed). */
@EventBusSubscriber(modid = TitanRiftMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModRegistry.RIFT_STALKER.get(), StalkerRenderer::new);
        e.registerEntityRenderer(ModRegistry.CRYSTAL_GOLEM.get(), GolemRenderer::new);
        e.registerEntityRenderer(ModRegistry.VOID_WISP.get(), WispRenderer::new);
    }

    private static ResourceLocation tex(String name) {
        return TitanRiftMod.id("textures/entity/" + name + ".png");
    }

    static class StalkerRenderer extends HumanoidMobRenderer<RiftStalker, HumanoidModel<RiftStalker>> {
        private static final ResourceLocation TEX = tex("rift_stalker");
        StalkerRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5f);
        }
        @Override public ResourceLocation getTextureLocation(RiftStalker entity) { return TEX; }
    }

    static class GolemRenderer extends HumanoidMobRenderer<CrystalGolem, HumanoidModel<CrystalGolem>> {
        private static final ResourceLocation TEX = tex("crystal_golem");
        GolemRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.9f);
        }
        @Override protected void scale(CrystalGolem entity, PoseStack stack, float partialTick) { stack.scale(1.7f, 1.7f, 1.7f); }
        @Override public ResourceLocation getTextureLocation(CrystalGolem entity) { return TEX; }
    }

    static class WispRenderer extends MobRenderer<VoidWisp, GhastModel<VoidWisp>> {
        private static final ResourceLocation TEX = tex("void_wisp");
        WispRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new GhastModel<>(ctx.bakeLayer(ModelLayers.GHAST)), 0.4f);
        }
        @Override protected void scale(VoidWisp entity, PoseStack stack, float partialTick) { stack.scale(1.1f, 1.1f, 1.1f); }
        @Override public ResourceLocation getTextureLocation(VoidWisp entity) { return TEX; }
    }
}
