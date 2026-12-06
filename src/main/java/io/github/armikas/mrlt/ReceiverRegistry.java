package io.github.armikas.mrlt;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ReceiverRegistry {

    private static final Map<UUID, HRXBlockEntity> RECEIVERS = new HashMap<>();
    public static void register(UUID receiverId, HRXBlockEntity receiver) {
        RECEIVERS.put(receiverId, receiver);
    }
    public static HRXBlockEntity get(UUID receiverId) {
        return RECEIVERS.get(receiverId);
    }
    public static void unregister(UUID receiverId, HRXBlockEntity receiver) {
        RECEIVERS.remove(receiverId, receiver);
    }
}
