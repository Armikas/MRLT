package io.github.armikas.mrlt;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ReceiverRegistry {

    // Several live HRXs can share one UUID (copies made with /clone, schematics, etc.).
    // Every live copy receives the signal.
    private static final Map<UUID, Set<HRXBlockEntity>> RECEIVERS = new HashMap<>();

    public static void register(UUID receiverId, HRXBlockEntity receiver) {
        RECEIVERS.computeIfAbsent(receiverId, id -> new LinkedHashSet<>()).add(receiver);
    }

    // Returns a copy, so receivers may register or unregister while the caller loops over it.
    public static List<HRXBlockEntity> getAll(UUID receiverId) {
        Set<HRXBlockEntity> receivers = RECEIVERS.get(receiverId);
        return receivers == null ? List.of() : List.copyOf(receivers);
    }

    public static void unregister(UUID receiverId, HRXBlockEntity receiver) {
        Set<HRXBlockEntity> receivers = RECEIVERS.get(receiverId);
        if (receivers != null) {
            receivers.remove(receiver);
            if (receivers.isEmpty()) {
                RECEIVERS.remove(receiverId);
            }
        }
    }
    // Called when the server stops, so nothing survives into the next world or session.
    public static void clear() {
        RECEIVERS.clear();
    }
}