package dev.kizuna.meridian.decor.clienttest;

import net.minecraft.world.phys.Vec3;

/** 定机位：镜头挂到别处原版就不画玩家自己，所以仍挂在身上用第三人称，算完镜头再由 SideCameraMixin 钉到这里。 */
public final class SideCamera {
    public record Pin(Vec3 position, float yaw, float pitch) { }

    private static volatile Pin pin;

    private SideCamera() { }

    public static Pin pin() {
        return pin;
    }

    static void look(Vec3 eye, Vec3 target) {
        var to = target.subtract(eye);
        pin = new Pin(eye, (float) Math.toDegrees(Math.atan2(-to.x, to.z)),
                (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
    }

    static void release() {
        pin = null;
    }
}
