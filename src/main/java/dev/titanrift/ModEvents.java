package dev.titanrift;

import dev.titanrift.RiftPortals.RiftPortalShape;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = TitanRiftMod.MODID)
public final class ModEvents {
    private static final net.minecraft.resources.ResourceLocation LOW_GRAVITY = TitanRiftMod.id("rift_low_gravity");

    private ModEvents() {}

    /** Flint & steel on a titan-block frame opens the portal (Nether only). */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.FLINT_AND_STEEL) || event.getFace() == null) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos().relative(event.getFace());
        if (!level.getBlockState(pos).isAir()) return;

        RiftPortalShape shape = RiftPortalShape.find(level, pos);
        if (shape == null) return;

        Player player = event.getEntity();
        event.setCanceled(true);
        if (level.dimension() != Level.NETHER) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.titanrift.nether_only"), true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }
        if (!level.isClientSide) {
            shape.createPortalBlocks(level);
            level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    /** Rift mechanics: low gravity inside the dimension + armor set bonus. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        boolean inRift = player.level().dimension() == ModRegistry.TITAN_RIFT_LEVEL;

        AttributeInstance gravity = player.getAttribute(Attributes.GRAVITY);
        if (gravity != null) {
            if (inRift && !gravity.hasModifier(LOW_GRAVITY)) {
                gravity.addTransientModifier(new AttributeModifier(LOW_GRAVITY, -0.35, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!inRift && gravity.hasModifier(LOW_GRAVITY)) {
                gravity.removeModifier(LOW_GRAVITY);
            }
        }
        if (!player.level().isClientSide && player.tickCount % 20 == 0 && hasFullRiftSet(player)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 320, 0, true, false, true));
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player p && hasFullRiftSet(p)) event.setCanceled(true);
    }

    private static boolean hasFullRiftSet(Player p) {
        return p.getItemBySlot(EquipmentSlot.HEAD).is(ModRegistry.RIFT_HELMET.get())
                && p.getItemBySlot(EquipmentSlot.CHEST).is(ModRegistry.RIFT_CHESTPLATE.get())
                && p.getItemBySlot(EquipmentSlot.LEGS).is(ModRegistry.RIFT_LEGGINGS.get())
                && p.getItemBySlot(EquipmentSlot.FEET).is(ModRegistry.RIFT_BOOTS.get());
    }
}
