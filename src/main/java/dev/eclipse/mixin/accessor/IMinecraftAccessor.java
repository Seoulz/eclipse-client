package dev.eclipse.mixin.accessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface IMinecraftAccessor {

    @Accessor("rightClickDelay")
    int eclipse$getRightClickDelay();

    @Accessor("rightClickDelay")
    void eclipse$setRightClickDelay(int delay);

    @Accessor("timer")
    Timer eclipse$getTimer();
}
