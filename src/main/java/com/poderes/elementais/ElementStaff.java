package com.poderes.elementais;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Bastao de um elemento. Segurar o botao direito = carregar (a mao real do jogador levanta
 * no estilo "arco" e um anel gira em volta dela). Soltar = lancar o poder.
 * Agachar + botao direito = trocar de poder.
 */
public class ElementStaff extends Item {
    private final Element element;

    public ElementStaff(Element element, Properties props) {
        super(props);
        this.element = element;
    }

    @Override public int getUseDuration(ItemStack stack, LivingEntity entity) { return 72000; }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BOW; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide && player instanceof ServerPlayer sp) {
                int idx = Powers.cycle(sp, element);
                sp.displayClientMessage(Component.literal(element.color + "§l" + element.names[idx] + " §7(" + (idx + 1) + "/5)"), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            int left = Powers.cooldownLeft(sp, element, Powers.index(sp, element));
            if (left > 0) {
                sp.displayClientMessage(Component.literal("§c" + element.names[Powers.index(sp, element)] + " recarregando: " + String.format("%.1f", left / 20.0) + "s"), true);
                return InteractionResultHolder.fail(stack);
            }
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    private SimpleParticleType ringParticle() {
        return switch (element) {
            case FIRE -> ModParticles.FIRE_EMBER;
            case WATER -> ModParticles.WATER_MIST;
            case EARTH -> ModParticles.EARTH_DUST;
            case AIR -> ModParticles.AIR_SWIRL;
            case LIGHTNING -> ModParticles.LIGHTNING_SPARK;
        };
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel sl) || !(entity instanceof ServerPlayer p)) return;
        int used = getUseDuration(stack, entity) - remaining;
        // anel girando em volta da mao direita
        Vec3 look = p.getLookAngle();
        Vec3 up = new Vec3(0, 1, 0);
        Vec3 right = look.cross(up).normalize();
        Vec3 hand = p.getEyePosition().add(look.scale(0.7)).add(right.scale(0.4)).add(0, -0.35, 0);
        Vec3 v = right.cross(look).normalize();
        int pts = 6;
        double radius = 0.3 + Math.min(used, 40) * 0.004;
        for (int k = 0; k < pts; k++) {
            double a = used * 0.45 + k * Math.PI * 2 / pts;
            Vec3 q = hand.add(right.scale(Math.cos(a) * radius)).add(v.scale(Math.sin(a) * radius));
            Fx.s(sl, ringParticle(), q, Vec3.ZERO);
        }
        if (used == 20 || used == 40) {
            Util.sound(sl, p.position(), SoundEvents.EXPERIENCE_ORB_PICKUP, 0.8f, used == 20 ? 1.0f : 1.4f);
            Fx.spread(sl, ringParticle(), hand, 10, 0.2, 0.12);
            p.displayClientMessage(Component.literal(element.color + "Nível " + (used == 20 ? 2 : 3)), true);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(level instanceof ServerLevel) || !(entity instanceof ServerPlayer p)) return;
        int used = getUseDuration(stack, entity) - timeLeft;
        if (used < 6) return;
        int lv = used >= 40 ? 3 : (used >= 20 ? 2 : 1);
        if (Powers.cast(p, element, Powers.index(p, element), lv)) {
            p.swing(InteractionHand.MAIN_HAND, true);
        }
    }
}
