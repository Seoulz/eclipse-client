package dev.eclipse.module.player;

import dev.eclipse.module.Category;
import dev.eclipse.module.Module;

/**
 * Client-side crafting-grid carry is server-dependent; this module is a placeholder for future
 * container mixins. Toggle for organization / keybind only.
 */
public final class XCarry extends Module {

    public XCarry() {
        super(
                "XCarry",
                "Marks intent to use crafting slots as extra storage (server may reject)",
                Category.PLAYER,
                -1);
    }
}
