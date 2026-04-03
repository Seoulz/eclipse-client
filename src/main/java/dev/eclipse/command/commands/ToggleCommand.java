package dev.eclipse.command.commands;

import dev.eclipse.command.Command;
import dev.eclipse.command.CommandManager;
import dev.eclipse.module.Module;
import dev.eclipse.module.ModuleManager;

public class ToggleCommand extends Command {

    public ToggleCommand() {
        super("toggle", new String[] {"t"}, "toggle <module>");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            CommandManager.getInstance().sendMessage("Usage: " + getSyntax());
            return;
        }
        String moduleName = String.join(" ", args);
        Module module = ModuleManager.getInstance().getModule(moduleName);
        if (module == null) {
            CommandManager.getInstance().sendMessage("No module named \"" + moduleName + "\".");
            return;
        }
        module.toggle();
        CommandManager.getInstance()
                .sendMessage(module.getName() + " is now " + (module.isEnabled() ? "enabled" : "disabled") + ".");
    }
}
