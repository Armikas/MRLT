package io.github.armikas.mrlt;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// Client-side only: receives transmission results from the server.
// Never call this class from server code.
public final class HTXResultClient {

    private static HTXResultPayload lastResult;
    private static long receivedAtTick;

    private HTXResultClient() {
    }

    public static void handle(HTXResultPayload payload, IPayloadContext context) {
        // Runs on the client main thread (NeoForge's default for this registration).
        var level = Minecraft.getInstance().level;

        lastResult = payload;
        receivedAtTick = level != null ? level.getGameTime() : 0L;
    }

    public static HTXResultPayload lastResult() {
        return lastResult;
    }

    public static long receivedAtTick() {
        return receivedAtTick;
    }
}