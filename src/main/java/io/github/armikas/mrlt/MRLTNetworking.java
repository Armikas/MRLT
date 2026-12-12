package io.github.armikas.mrlt;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class MRLTNetworking {

    private MRLTNetworking() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                HTXTransmitPayload.TYPE,
                HTXTransmitPayload.STREAM_CODEC,
                (payload, context) -> {

                    // Reject invalid redstone levels.
                    // Accept normal destination levels (1-14)
                    // and the reserved emergency level (15).
                    if (payload.signalLevel() < 1 || payload.signalLevel() > 15) {
                        return;
                    }

                    var player = context.player();

                    var hand = payload.offHand()
                            ? net.minecraft.world.InteractionHand.OFF_HAND
                            : net.minecraft.world.InteractionHand.MAIN_HAND;

                    var stack = player.getItemInHand(hand);

                    // Reject transmission if the player is not holding an HTX.
                    if (!stack.is(MRLT.HTX.get())) {
                        return;
                    }

                    var receiverId = stack.get(ModDataComponents.BOUND_RECEIVER.get());
                    // Check whether the HTX is bound to a receiver.
                    if (receiverId == null) {
                        player.displayClientMessage(
                                net.minecraft.network.chat.Component.literal(
                                        "HTX not bound"
                                ),
                                true
                        );
                        return;
                    }
                    var receiver = ReceiverRegistry.get(receiverId);
                    if (receiver != null) {
                        receiver.receiveSignal(payload.signalLevel());

                        player.displayClientMessage(
                                net.minecraft.network.chat.Component.literal(
                                        "Level " + payload.signalLevel() + " delivered"
                                ),
                                true
                        );
                    } else {
                        player.displayClientMessage(
                                net.minecraft.network.chat.Component.literal(
                                        "Receiver unavailable"
                                ),
                                true
                        );
                    }
                }
        );
        registrar.playToServer(
                HTXConfigurePayload.TYPE,
                HTXConfigurePayload.STREAM_CODEC,
                MRLTNetworking::handleConfigure
        );
        registrar.playToServer(
                HTXQuickAccessPayload.TYPE,
                HTXQuickAccessPayload.STREAM_CODEC,
                MRLTNetworking::handleQuickAccess
        );
        registrar.playToServer(
                HTXUnbindPayload.TYPE,
                HTXUnbindPayload.STREAM_CODEC,
                MRLTNetworking::handleUnbind
        );
    }
    private static void handleConfigure(
            HTXConfigurePayload payload,
            IPayloadContext context
    ) {
        // Reject channels outside 1-15.
        if (payload.channel() < 1
                || payload.channel() > HTXConfiguration.CHANNEL_COUNT) {
            return;
        }

        // Reject control characters; an empty label resets to the default name.
        String label = payload.label().trim();

        for (char c : label.toCharArray()) {
            if (Character.isISOControl(c)) {
                return;
            }
        }

        if (label.isEmpty()) {
            label = "Channel " + payload.channel();
        }

        var player = context.player();

        var hand = payload.offHand()
                ? net.minecraft.world.InteractionHand.OFF_HAND
                : net.minecraft.world.InteractionHand.MAIN_HAND;

        var stack = player.getItemInHand(hand);

        // The player must hold a bound HTX; configuration exists only while bound.
        if (!stack.is(MRLT.HTX.get())
                || !stack.has(ModDataComponents.BOUND_RECEIVER.get())) {
            return;
        }

        HTXConfiguration configuration =
                stack.get(ModDataComponents.HTX_CONFIGURATION.get());

        if (configuration == null) {
            configuration = HTXConfiguration.createDefault();
        }

        stack.set(
                ModDataComponents.HTX_CONFIGURATION.get(),
                configuration.withChannelLabel(payload.channel(), label)
        );
    }
    private static void handleQuickAccess(
            HTXQuickAccessPayload payload,
            IPayloadContext context
    ) {
        // Reject channels outside 1-15.
        if (payload.channel() < 1
                || payload.channel() > HTXConfiguration.CHANNEL_COUNT) {
            return;
        }

        var player = context.player();

        var hand = payload.offHand()
                ? net.minecraft.world.InteractionHand.OFF_HAND
                : net.minecraft.world.InteractionHand.MAIN_HAND;

        var stack = player.getItemInHand(hand);

        // The player must hold a bound HTX; configuration exists only while bound.
        if (!stack.is(MRLT.HTX.get())
                || !stack.has(ModDataComponents.BOUND_RECEIVER.get())) {
            return;
        }

        HTXConfiguration configuration =
                stack.get(ModDataComponents.HTX_CONFIGURATION.get());

        if (configuration == null) {
            configuration = HTXConfiguration.createDefault();
        }

        stack.set(
                ModDataComponents.HTX_CONFIGURATION.get(),
                configuration.withQuickAccessChannel(payload.channel())
        );
    }
    private static void handleUnbind(
            HTXUnbindPayload payload,
            IPayloadContext context
    ) {
        var player = context.player();

        var hand = payload.offHand()
                ? net.minecraft.world.InteractionHand.OFF_HAND
                : net.minecraft.world.InteractionHand.MAIN_HAND;

        var stack = player.getItemInHand(hand);

        // The player must actually hold a bound HTX.
        if (!stack.is(MRLT.HTX.get())
                || !stack.has(ModDataComponents.BOUND_RECEIVER.get())) {
            return;
        }

        // Unbinding clears the binding and all binding-specific configuration.
        stack.remove(ModDataComponents.BOUND_RECEIVER.get());
        stack.remove(ModDataComponents.HTX_CONFIGURATION.get());

        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal("HTX unbound"),
                true
        );
    }
}