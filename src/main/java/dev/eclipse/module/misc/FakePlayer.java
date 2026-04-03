package dev.eclipse.module.misc;

import com.mojang.authlib.GameProfile;
import dev.eclipse.module.Category;
import dev.eclipse.module.Module;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;

public class FakePlayer extends Module {

    private static final int FAKE_ENTITY_ID = -1337;
    private RemotePlayer fakePlayer;

    public FakePlayer() {
        super("FakePlayer", "Spawns a client-side copy of yourself", Category.MISC, -1);
    }

    @Override
    protected void onEnable() {
        if (!PlayerUtil.isInGame()) {
            toggle();
            return;
        }

        Minecraft mc = PlayerUtil.mc();
        LocalPlayer player = PlayerUtil.player();
        ClientLevel level = mc.level;

        GameProfile profile = player.getGameProfile();
        fakePlayer = new RemotePlayer(level, profile);
        fakePlayer.setId(FAKE_ENTITY_ID);
        fakePlayer.copyPosition(player);
        fakePlayer.setYRot(player.getYRot());
        fakePlayer.setXRot(player.getXRot());
        fakePlayer.yHeadRot = player.yHeadRot;
        fakePlayer.yBodyRot = player.yBodyRot;
        fakePlayer.getInventory().replaceWith(player.getInventory());

        level.addEntity(FAKE_ENTITY_ID, fakePlayer);
    }

    @Override
    protected void onDisable() {
        if (fakePlayer != null) {
            fakePlayer.discard();
            fakePlayer = null;
        }
    }
}
