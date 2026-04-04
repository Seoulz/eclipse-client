package dev.eclipse.command;

import dev.eclipse.command.commands.BindCommand;
import dev.eclipse.command.commands.ConfigCommand;
import dev.eclipse.command.commands.FriendCommand;
import dev.eclipse.command.commands.HelpCommand;
import dev.eclipse.command.commands.HClipCommand;
import dev.eclipse.command.commands.PanicCommand;
import dev.eclipse.command.commands.PeekCommand;
import dev.eclipse.command.commands.PrefixCommand;
import dev.eclipse.command.commands.ToggleCommand;
import dev.eclipse.command.commands.VClipCommand;
import dev.eclipse.command.commands.WaypointCommand;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class CommandManager {

    private static final CommandManager INSTANCE = new CommandManager();

    private final List<Command> commands = new ArrayList<>();
    private String prefix = ".";

    private CommandManager() {}

    public static CommandManager getInstance() {
        return INSTANCE;
    }

    public void init() {
        commands.clear();
        commands.add(new ToggleCommand());
        commands.add(new BindCommand());
        commands.add(new PrefixCommand());
        commands.add(new FriendCommand());
        commands.add(new HelpCommand());
        commands.add(new HClipCommand());
        commands.add(new VClipCommand());
        commands.add(new ConfigCommand());
        commands.add(new WaypointCommand());
        commands.add(new PanicCommand());
        commands.add(new PeekCommand());
    }

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix != null && !prefix.isEmpty() ? prefix : ".";
    }

    public List<Command> getCommands() {
        return Collections.unmodifiableList(commands);
    }

    public boolean handleChat(String message) {
        if (message == null || !message.startsWith(prefix)) {
            return false;
        }

        String rest = message.substring(prefix.length()).trim();
        if (rest.isEmpty()) {
            sendMessage("Type " + prefix + "help for commands.");
            return true;
        }

        String[] parts = rest.split("\\s+");
        String cmdName = parts[0];
        String[] args = new String[parts.length - 1];
        System.arraycopy(parts, 1, args, 0, args.length);

        for (Command c : commands) {
            if (c.getName().equalsIgnoreCase(cmdName)) {
                c.execute(args);
                return true;
            }
            for (String alias : c.getAliases()) {
                if (alias.equalsIgnoreCase(cmdName)) {
                    c.execute(args);
                    return true;
                }
            }
        }

        sendMessage("Unknown command: " + cmdName.toLowerCase(Locale.ROOT));
        return true;
    }

    public void sendMessage(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui == null || mc.gui.getChat() == null) {
            return;
        }
        Component line =
                Component.literal("[Eclipse] ")
                        .withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(text).withStyle(ChatFormatting.RESET));
        mc.gui.getChat().addMessage(line);
    }
}
