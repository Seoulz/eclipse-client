package dev.eclipse.command.commands;

import dev.eclipse.command.Command;
import dev.eclipse.command.CommandManager;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.player.LocalPlayer;

public class HClipCommand extends Command {

    public HClipCommand() {
        super("hclip", new String[0], "hclip <distance>");
    }

    @Override
    public void execute(String[] args) {
        if (args.length != 1) {
            CommandManager.getInstance().sendMessage("Usage: " + getSyntax());
            return;
        }
        double distance;
        try {
            distance = Double.parseDouble(args[0]);
        } catch (NumberFormatException e) {
            CommandManager.getInstance().sendMessage("Invalid number: " + args[0]);
            return;
        }

        if (!PlayerUtil.isInGame()) {
            CommandManager.getInstance().sendMessage("Not in game.");
            return;
        }

        LocalPlayer player = PlayerUtil.player();
        double yawRad = Math.toRadians(player.getYRot());
        double dx = -Math.sin(yawRad) * distance;
        double dz = Math.cos(yawRad) * distance;
        double nx = player.getX() + dx;
        double ny = player.getY();
        double nz = player.getZ() + dz;
        player.setPos(nx, ny, nz);
        CommandManager.getInstance().sendMessage("H-clipped " + distance + " blocks.");
    }
}
