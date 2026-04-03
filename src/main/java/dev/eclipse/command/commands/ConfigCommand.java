package dev.eclipse.command.commands;

import dev.eclipse.command.Command;
import dev.eclipse.command.CommandManager;
import dev.eclipse.config.ConfigManager;
import java.util.List;

public class ConfigCommand extends Command {

    public ConfigCommand() {
        super("config", new String[] {"cfg"}, "config save | config load | config list");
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
            case "save" -> {
                cfg.saveAll();
                CommandManager.getInstance().sendMessage("[Config] Saved all settings.");
            }
            case "load" -> {
                cfg.loadAll();
                CommandManager.getInstance().sendMessage("[Config] Loaded all settings.");
            }
            case "list" -> {
                List<String> profiles = cfg.getProfiles();
                if (profiles.isEmpty()) {
                    CommandManager.getInstance().sendMessage("[Config] No profiles in profiles/ yet.");
                    return;
                }
                CommandManager.getInstance().sendMessage("[Config] Profiles (" + profiles.size() + "):");
                for (String name : profiles) {
                    CommandManager.getInstance().sendMessage("  " + name);
                }
            }
            default -> CommandManager.getInstance().sendMessage("Usage: " + getSyntax());
        }
    }
}
