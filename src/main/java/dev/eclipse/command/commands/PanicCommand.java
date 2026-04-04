package dev.eclipse.command.commands;

import dev.eclipse.command.Command;
import dev.eclipse.command.CommandManager;
import dev.eclipse.module.Module;
import dev.eclipse.module.ModuleManager;

public class PanicCommand extends Command {

    public PanicCommand() {
        super("panic", new String[] {"pnc"}, "panic — disable every module");
    }

    @Override
    public void execute(String[] args) {
        int n = 0;
        for (Module m : ModuleManager.getInstance().getModules()) {
            if (m.isEnabled()) {
                m.forceDisable();
                n++;
            }
        }
        CommandManager.getInstance().sendMessage("Panic: disabled " + n + " module(s).");
    }
}
