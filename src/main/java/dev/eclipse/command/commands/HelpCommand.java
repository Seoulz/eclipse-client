package dev.eclipse.command.commands;

import dev.eclipse.command.Command;
import dev.eclipse.command.CommandManager;

public class HelpCommand extends Command {

    public HelpCommand() {
        super("help", new String[] {"h", "?"}, "help");
    }

    @Override
    public void execute(String[] args) {
        CommandManager mgr = CommandManager.getInstance();
        String p = mgr.getPrefix();
        mgr.sendMessage("Commands:");
        for (var cmd : mgr.getCommands()) {
            mgr.sendMessage("  " + p + cmd.getSyntax());
        }
    }
}
