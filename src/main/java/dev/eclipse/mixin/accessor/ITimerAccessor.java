package dev.eclipse.mixin.accessor;

import net.minecraft.client.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Timer.class)
public interface ITimerAccessor {

    @Accessor("msPerTick")
    float eclipse$getMsPerTick();

    @Mutable
    @Accessor("msPerTick")
    void eclipse$setMsPerTick(float msPerTick);
}
