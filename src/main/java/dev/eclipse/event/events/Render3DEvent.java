package dev.eclipse.event.events;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.eclipse.event.Event;
import net.minecraft.client.Camera;

public class Render3DEvent extends Event {

    public final PoseStack matrices;
    public final float tickDelta;
    public final Camera camera;

    public Render3DEvent(PoseStack matrices, float tickDelta, Camera camera) {
        this.matrices = matrices;
        this.tickDelta = tickDelta;
        this.camera = camera;
    }
}
