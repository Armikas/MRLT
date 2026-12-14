package io.github.armikas.mrlt;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// Client-side only: receives transmission results from the server.
// Never call this class from server code.
public final class HTXResultClient {

    private static HTXResultPayload lastResult;
    private static long receivedAtTick;

    // Game tick at which the normal-channel cooldown ends, as last reported by the server.
    private static long normalReadyAtTick;

    private HTXResultClient() {
    }

    public static void handle(HTXResultPayload payload, IPayloadContext context) {
        // Runs on the client main thread (NeoForge's default for this registration).
        var level = Minecraft.getInstance().level;

        lastResult = payload;
        receivedAtTick = level != null ? level.getGameTime() : 0L;

        // DELIVERED carries the full cooldown that just started; COOLDOWN carries
        // the time still remaining. Quick Access has its own cooldown, tracked separately.
        if (!payload.quickAccess()
                && (payload.result() == HTXResultPayload.DELIVERED
                || payload.result() == HTXResultPayload.COOLDOWN)) {
            normalReadyAtTick = receivedAtTick + payload.cooldownTicks();
        }
    }

    public static HTXResultPayload lastResult() {
        return lastResult;
    }

    public static long receivedAtTick() {
        return receivedAtTick;
    }

    public static long normalReadyAtTick() {
        return normalReadyAtTick;
    }
}