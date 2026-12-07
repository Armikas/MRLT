package io.github.armikas.mrlt;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class MRLTNetworking {

    private MRLTNetworking() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                HTXTransmitPayload.TYPE,
                HTXTransmitPayload.STREAM_CODEC,
                (payload, context) -> {
                    var player = context.player();

                    var hand = payload.offHand()
                            ? net.minecraft.world.InteractionHand.OFF_HAND
                            : net.minecraft.world.InteractionHand.MAIN_HAND;

                    var stack = player.getItemInHand(hand);
                    var receiverId = stack.get(ModDataComponents.BOUND_RECEIVER.get());
                    var receiver = receiverId != null
                            ? ReceiverRegistry.get(receiverId)
                            : null;
                    if (receiver != null) {
                        receiver.receiveSignal(payload.signalLevel());
                    }

                    MRLT.LOGGER.info(
                            "Server HTX transmit: level {}, receiver {}, lookup {}",
                            payload.signalLevel(),
                            receiverId,
                            receiver != null ? "FOUND" : "NOT FOUND"
                    );

                }
        );
    }
}