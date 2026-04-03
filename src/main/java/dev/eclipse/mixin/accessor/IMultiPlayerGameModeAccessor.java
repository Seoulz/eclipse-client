package dev.eclipse.mixin.accessor;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MultiPlayerGameMode.class)
public interface IMultiPlayerGameModeAccessor {

    @Accessor("destroyDelay")
    int eclipse$getDestroyDelay();

    @Accessor("destroyDelay")
    void eclipse$setDestroyDelay(int delay);

    @Accessor("destroyProgress")
    float eclipse$getDestroyProgress();

    @Accessor("destroyProgress")
    void eclipse$setDestroyProgress(float progress);
}
