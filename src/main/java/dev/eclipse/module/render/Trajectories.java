package dev.eclipse.module.render;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.Render3DEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.ExperienceBottleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.SplashPotionItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.awt.Color;

public final class Trajectories extends Module {

    private static final int MAX_ITERATIONS = 300;
    private static final int ARC_COLOR = new Color(255, 255, 255).getRGB();
    private static final int IMPACT_COLOR = new Color(255, 50, 50).getRGB();

    public Trajectories() {
        super("Trajectories", "Predicts projectile landing position", Category.RENDER, -1);
    }

    @EventHandler
    public void onRender3D(Render3DEvent event) {
        if (!PlayerUtil.isInGame()) return;
        Minecraft mc = PlayerUtil.mc();

        ItemStack held = mc.player.getMainHandItem();
        if (held.isEmpty()) held = mc.player.getOffhandItem();
        if (held.isEmpty()) return;

        ProjectileProperties props = getProjectileProperties(held, mc);
        if (props == null) return;

        Vec3 eyePos = mc.player.getEyePosition(event.tickDelta);
        Vec3 lookVec = mc.player.getViewVector(event.tickDelta);
        Vec3 velocity = lookVec.scale(props.initialSpeed);

        event.matrices.pushPose();

        Vec3 pos = eyePos;
        Vec3 vel = velocity;

        for (int i = 0; i < MAX_ITERATIONS; i++) {
            Vec3 nextPos = pos.add(vel);

            BlockHitResult hit = mc.level.clip(new ClipContext(
                    pos, nextPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));

            if (hit.getType() != HitResult.Type.MISS) {
                RenderUtil.drawLine(event.matrices, pos, hit.getLocation(), ARC_COLOR, 2.0f);

                net.minecraft.world.phys.AABB impactBox = new net.minecraft.world.phys.AABB(
                        hit.getLocation().subtract(0.15, 0.15, 0.15),
                        hit.getLocation().add(0.15, 0.15, 0.15));
                RenderUtil.drawFilledBox(event.matrices, impactBox, IMPACT_COLOR, 0.6f);
                break;
            }

            RenderUtil.drawLine(event.matrices, pos, nextPos, ARC_COLOR, 1.5f);

            vel = vel.scale(props.drag);
            vel = vel.add(0, -props.gravity, 0);
            pos = nextPos;
        }

        event.matrices.popPose();
    }

    private ProjectileProperties getProjectileProperties(ItemStack stack, Minecraft mc) {
        Item item = stack.getItem();

        if (item instanceof BowItem) {
            if (!mc.player.isUsingItem()) return null;
            int charge = mc.player.getTicksUsingItem();
            float power = BowItem.getPowerForTime(charge);
            if (power < 0.1f) return null;
            return new ProjectileProperties(power * 3.0, 0.05, 0.99);
        }
        if (item instanceof CrossbowItem) {
            return new ProjectileProperties(3.15, 0.05, 0.99);
        }
        if (item instanceof EnderpearlItem || item instanceof SnowballItem || item instanceof EggItem) {
            return new ProjectileProperties(1.5, 0.03, 0.99);
        }
        if (item instanceof ExperienceBottleItem) {
            return new ProjectileProperties(0.7, 0.07, 0.99);
        }
        if (item instanceof SplashPotionItem || item instanceof LingeringPotionItem) {
            return new ProjectileProperties(0.5, 0.05, 0.99);
        }
        if (item instanceof TridentItem) {
            return new ProjectileProperties(2.5, 0.05, 0.99);
        }
        return null;
    }

    private record ProjectileProperties(double initialSpeed, double gravity, double drag) {}
}
