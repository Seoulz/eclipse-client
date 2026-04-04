package dev.eclipse.command.commands;

import dev.eclipse.command.Command;
import dev.eclipse.command.CommandManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public class PeekCommand extends Command {

    public PeekCommand() {
        super("peek", new String[] {}, "peek — list container component in main hand (shulker, bundle, …)");
    }

    @Override
    public void execute(String[] args) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        ItemStack stack = mc.player.getMainHandItem();
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null) {
            CommandManager.getInstance().sendMessage("Main hand has no CONTAINER data.");
            return;
        }
        boolean any = false;
        for (ItemStack ignored : contents.nonEmptyItems()) {
            any = true;
            break;
        }
        if (!any) {
            CommandManager.getInstance().sendMessage("Container is empty.");
            return;
        }
        CommandManager.getInstance().sendMessage("Contents:");
        for (ItemStack s : contents.nonEmptyItems()) {
            CommandManager.getInstance()
                    .sendMessage("  " + s.getCount() + "x " + s.getHoverName().getString());
        }
    }
}
