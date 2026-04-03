package dev.eclipse.command.commands;

import dev.eclipse.command.Command;
import dev.eclipse.command.CommandManager;
import dev.eclipse.util.PlayerUtil;
import dev.eclipse.util.Waypoint;
import dev.eclipse.util.WaypointManager;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;

public class WaypointCommand extends Command {

    private static final int DEFAULT_COLOR = 0xFF3B82F6;

    public WaypointCommand() {
        super("waypoint", new String[] {"wp"}, "waypoint add <name> | waypoint remove <name> | waypoint list | waypoint clear");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            CommandManager.getInstance().sendMessage("Usage: " + getSyntax());
            return;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        WaypointManager manager = WaypointManager.getInstance();

        switch (sub) {
            case "add" -> {
                if (args.length < 2) {
                    CommandManager.getInstance().sendMessage("Usage: waypoint add <name>");
                    return;
                }
                if (!PlayerUtil.isInGame()) {
                    CommandManager.getInstance().sendMessage("Not in game.");
                    return;
                }
                LocalPlayer player = PlayerUtil.player();
                Level level = PlayerUtil.world();
                String name = joinArgs(args, 1);
                int x = player.blockPosition().getX();
                int y = player.blockPosition().getY();
                int z = player.blockPosition().getZ();
                String dim = WaypointManager.dimensionKey(level);
                Waypoint wp = new Waypoint(name, x, y, z, dim, DEFAULT_COLOR, true);
                manager.addWaypoint(wp);
                CommandManager.getInstance().sendMessage("[Waypoints] Added \"" + name + "\" at " + x + ", " + y + ", " + z + " (" + dim + ")");
            }
            case "remove" -> {
                if (args.length < 2) {
                    CommandManager.getInstance().sendMessage("Usage: waypoint remove <name>");
                    return;
                }
                String name = joinArgs(args, 1);
                if (manager.removeWaypoint(name)) {
                    CommandManager.getInstance().sendMessage("[Waypoints] Removed \"" + name + "\".");
                } else {
                    CommandManager.getInstance().sendMessage("[Waypoints] No waypoint named \"" + name + "\".");
                }
            }
            case "list" -> {
                List<Waypoint> list = manager.getWaypoints();
                if (list.isEmpty()) {
                    CommandManager.getInstance().sendMessage("[Waypoints] No waypoints.");
                    return;
                }
                CommandManager.getInstance().sendMessage("[Waypoints] " + list.size() + " waypoint(s):");
                for (Waypoint w : list) {
                    CommandManager.getInstance()
                            .sendMessage(
                                    "  " + w.getName() + " — " + w.getX() + ", " + w.getY() + ", " + w.getZ()
                                            + " (" + w.getDimension() + ")"
                                            + (w.isEnabled() ? "" : " [off]"));
                }
            }
            case "clear" -> {
                manager.clearWaypoints();
                CommandManager.getInstance().sendMessage("[Waypoints] Cleared all waypoints.");
            }
            default -> CommandManager.getInstance().sendMessage("Usage: " + getSyntax());
        }
    }

    private static String joinArgs(String[] args, int from) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < args.length; i++) {
            if (i > from) {
                sb.append(' ');
            }
            sb.append(args[i]);
        }
        return sb.toString();
    }
}
