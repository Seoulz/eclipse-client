package dev.eclipse.module.combat;

import dev.eclipse.event.EventHandler;
import dev.eclipse.event.events.TickEvent;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.setting.BoolSetting;
import dev.eclipse.setting.DoubleSetting;
import dev.eclipse.setting.IntSetting;
import dev.eclipse.util.CombatTargets;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.TimerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class TriggerBot extends Module {

    private final DoubleSetting range =
            addSetting(new DoubleSetting("Range", "Max reach", 3.5, 3.0, 6.0));
    private final IntSetting cps = addSetting(new IntSetting("CPS", "Max attacks per second", 12, 1, 20));
    private final BoolSetting weaponOnly =
            addSetting(new BoolSetting("Weapon Only", "Require sword or axe", true));
    private final BoolSetting players = addSetting(new BoolSetting("Players", "Target players", true));

    private final TimerUtil timer = new TimerUtil();

    public TriggerBot() {
        super("TriggerBot", "Attacks the entity under your crosshair", Category.COMBAT, -1);
    }

    @EventHandler
    private void onTick(TickEvent event) {
        if (event.stage != TickEvent.Stage.PRE || !PlayerUtil.isInGame()) {
            return;
        }
        Minecraft mc = PlayerUtil.mc();
        LocalPlayer self = mc.player;
        if (mc.screen != null) {
            return;
        }

        if (weaponOnly.get()
                && !(self.getMainHandItem().getItem() instanceof SwordItem)
                && !(self.getMainHandItem().getItem() instanceof AxeItem)) {
            return;
        }

        long delay = 1000L / cps.get();
        if (!timer.hasElapsed(delay)) {
            return;
        }

        HitResult hit = mc.hitResult;
        if (hit == null || hit.getType() != HitResult.Type.ENTITY) {
            return;
        }
        Entity target = ((EntityHitResult) hit).getEntity();
        if (!(target instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        if (self.distanceTo(living) > range.get()) {
            return;
        }
        if (living instanceof Player p) {
            if (!players.get()) {
                return;
            }
            if (CombatTargets.isFriend(p)) {
                return;
            }
        }

        float yawTo = (float) Mth.wrapDegrees(Math.toDegrees(Math.atan2(
                living.getZ() - self.getZ(), living.getX() - self.getX())) - 90.0);
        float yawDiff = Mth.abs(Mth.wrapDegrees(yawTo - self.getYRot()));
        if (yawDiff > 35f) {
            return;
        }

        mc.gameMode.attack(self, living);
        self.swing(InteractionHand.MAIN_HAND);
        timer.reset();
    }
}
