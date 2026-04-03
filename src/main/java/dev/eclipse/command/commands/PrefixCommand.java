package dev.eclipse.command.commands;

import dev.eclipse.command.Command;
import dev.eclipse.command.CommandManager;

public class PrefixCommand extends Command {

    public PrefixCommand() {
        super("prefix", new String[0], "prefix <character(s)>");
    }

    @Override
    public void execute(String[] args) {
        if (args.length != 1) {
            CommandManager.getInstance().sendMessage("Usage: " + getSyntax());
            return;
        }
        CommandManager.getInstance().setPrefix(args[0]);
        CommandManager.getInstance().sendMessage("Command prefix set to \"" + args[0] + "\".");
    }
}
