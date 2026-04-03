package dev.eclipse.command.commands;

import dev.eclipse.command.Command;
import dev.eclipse.command.CommandManager;
import dev.eclipse.util.PlayerUtil;
import net.minecraft.client.player.LocalPlayer;

public class VClipCommand extends Command {

    public VClipCommand() {
        super("vclip", new String[0], "vclip <distance>");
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
        player.setPos(player.getX(), player.getY() + distance, player.getZ());
        CommandManager.getInstance().sendMessage("V-clipped " + distance + " blocks.");
    }
}
