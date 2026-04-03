package dev.eclipse.command.commands;

import dev.eclipse.command.Command;
import dev.eclipse.command.CommandManager;
import dev.eclipse.config.ConfigManager;
import java.util.Arrays;

public class FriendCommand extends Command {

    public FriendCommand() {
        super("friend", new String[] {"f"}, "friend add <name> | friend remove <name> | friend list");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            CommandManager.getInstance().sendMessage("Usage: " + getSyntax());
            return;
        }

        ConfigManager cfg = ConfigManager.getInstance();
        String sub = args[0].toLowerCase();
        switch (sub) {
            case "add" -> {
                if (args.length < 2) {
                    CommandManager.getInstance().sendMessage("Usage: friend add <name>");
                    return;
                }
                String name = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
                cfg.addFriend(name);
                cfg.saveFriends();
                CommandManager.getInstance().sendMessage("[Friends] Added \"" + name + "\".");
            }
            case "remove" -> {
                if (args.length < 2) {
                    CommandManager.getInstance().sendMessage("Usage: friend remove <name>");
                    return;
                }
                String name = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
                cfg.removeFriend(name);
                cfg.saveFriends();
                CommandManager.getInstance().sendMessage("[Friends] Removed \"" + name + "\".");
            }
            case "list" -> {
                if (cfg.getFriends().isEmpty()) {
                    CommandManager.getInstance().sendMessage("[Friends] No friends.");
                    return;
                }
                CommandManager.getInstance().sendMessage("[Friends] " + cfg.getFriends().size() + " friend(s):");
                for (String name : cfg.getFriends()) {
                    CommandManager.getInstance().sendMessage("  " + name);
                }
            }
            default -> CommandManager.getInstance().sendMessage("Usage: " + getSyntax());
        }
    }
}
