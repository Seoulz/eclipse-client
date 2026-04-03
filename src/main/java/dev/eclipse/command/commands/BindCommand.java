package dev.eclipse.command.commands;

import dev.eclipse.command.Command;
import dev.eclipse.command.CommandManager;
import dev.eclipse.module.Module;
import dev.eclipse.module.ModuleManager;
import java.lang.reflect.Field;
import java.util.Locale;
import org.lwjgl.glfw.GLFW;

public class BindCommand extends Command {

    public BindCommand() {
        super("bind", new String[] {"b"}, "bind <module> <key>");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 2) {
            CommandManager.getInstance().sendMessage("Usage: " + getSyntax());
            return;
        }

        String keyToken = args[args.length - 1];
        StringBuilder moduleNameBuilder = new StringBuilder();
        for (int i = 0; i < args.length - 1; i++) {
            if (i > 0) {
                moduleNameBuilder.append(' ');
            }
            moduleNameBuilder.append(args[i]);
        }
        String moduleName = moduleNameBuilder.toString();

        Module module = ModuleManager.getInstance().getModule(moduleName);
        if (module == null) {
            CommandManager.getInstance().sendMessage("No module named \"" + moduleName + "\".");
            return;
        }

        int key = parseGlfwKey(keyToken);
        if (key == GLFW.GLFW_KEY_UNKNOWN && !keyToken.equalsIgnoreCase("none")) {
            CommandManager.getInstance().sendMessage("Unknown key: " + keyToken);
            return;
        }

        module.setKeybind(key);
        if (key == -1 || key == GLFW.GLFW_KEY_UNKNOWN) {
            CommandManager.getInstance().sendMessage("Cleared keybind for " + module.getName() + ".");
        } else {
            CommandManager.getInstance().sendMessage("Bound " + module.getName() + " to " + keyToken + ".");
        }
    }

    static int parseGlfwKey(String token) {
        if (token == null || token.isEmpty()) {
            return GLFW.GLFW_KEY_UNKNOWN;
        }
        if (token.equalsIgnoreCase("none")) {
            return -1;
        }

        String normalized = token.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
        if (!normalized.startsWith("GLFW_KEY_")) {
            normalized = "GLFW_KEY_" + normalized;
        }

        try {
            Field f = GLFW.class.getField(normalized);
            return f.getInt(null);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return GLFW.GLFW_KEY_UNKNOWN;
        }
    }
}
