package io.github.armikas.mrlt;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class MRLTNetworking {
    // Starting values; to be tuned by in-game testing. 20 ticks = 1 second.
    private static final int NORMAL_COOLDOWN_TICKS = 40;
    private static final int QUICK_ACCESS_COOLDOWN_TICKS = 20;

    // Last successful transmission time (game time in ticks) per player.
    // Normal channels share one cooldown; Quick Access has its own.
    private static final java.util.Map<java.util.UUID, Long> LAST_NORMAL_TRANSMIT =
            new java.util.HashMap<>();
    private static final java.util.Map<java.util.UUID, Long> LAST_QUICK_TRANSMIT =
            new java.util.HashMap<>();

    private MRLTNetworking() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                HTXTransmitPayload.TYPE,
                HTXTransmitPayload.STREAM_CODEC,
                MRLTNetworking::handleTransmit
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
        registrar.playToClient(
                HTXResultPayload.TYPE,
                HTXResultPayload.STREAM_CODEC,
                HTXResultClient::handle
        );
    }
    private static void handleTransmit(HTXTransmitPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof net.minecraft.server.level.ServerPlayer player)) {
            return;
        }

        // Reject invalid redstone levels (1-15).
        if (payload.signalLevel() < 1 || payload.signalLevel() > 15) {
            sendResult(player, HTXResultPayload.REJECTED, payload.signalLevel(), 0, payload.quickAccess());
            return;
        }

        var hand = payload.offHand()
                ? net.minecraft.world.InteractionHand.OFF_HAND
                : net.minecraft.world.InteractionHand.MAIN_HAND;

        var stack = player.getItemInHand(hand);

        // Reject transmission if the player is not holding an HTX.
        if (!stack.is(MRLT.HTX.get())) {
            sendResult(player, HTXResultPayload.REJECTED, payload.signalLevel(), 0, payload.quickAccess());
            return;
        }

        var receiverId = stack.get(ModDataComponents.BOUND_RECEIVER.get());
        // Check whether the HTX is bound to a receiver.
        if (receiverId == null) {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("HTX not bound"),
                    true
            );
            sendResult(player, HTXResultPayload.NOT_BOUND, payload.signalLevel(), 0, payload.quickAccess());
            return;
        }
        long now = player.level().getGameTime();
        var lastTransmit = payload.quickAccess() ? LAST_QUICK_TRANSMIT : LAST_NORMAL_TRANSMIT;
        int cooldownTicks = payload.quickAccess()
                ? QUICK_ACCESS_COOLDOWN_TICKS
                : NORMAL_COOLDOWN_TICKS;

        Long last = lastTransmit.get(player.getUUID());
        if (last != null) {
            long elapsed = now - last;
            // elapsed < 0 means the stored time is from another world/session: ignore it.
            if (elapsed >= 0 && elapsed < cooldownTicks) {
                player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal("Cooldown active"),
                        true
                );
                // For COOLDOWN, the packet carries the ticks still remaining.
                sendResult(player, HTXResultPayload.COOLDOWN, payload.signalLevel(),
                        (int) (cooldownTicks - elapsed), payload.quickAccess());
                return;
            }
        }
        var receiver = ReceiverRegistry.get(receiverId);
        if (receiver != null) {
            receiver.receiveSignal(payload.signalLevel());
            lastTransmit.put(player.getUUID(), now);

            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(
                            "Level " + payload.signalLevel() + " delivered"
                    ),
                    true
            );
            // For DELIVERED, the packet carries the full cooldown that just started.
            sendResult(player, HTXResultPayload.DELIVERED, payload.signalLevel(),
                    cooldownTicks, payload.quickAccess());
        } else {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("Receiver unavailable"),
                    true
            );
            sendResult(player, HTXResultPayload.RECEIVER_UNAVAILABLE, payload.signalLevel(),
                    0, payload.quickAccess());
        }
    }

    private static void sendResult(
            net.minecraft.server.level.ServerPlayer player,
            int result,
            int signalLevel,
            int cooldownTicks,
            boolean quickAccess
    ) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(
                player,
                new HTXResultPayload(result, signalLevel, cooldownTicks, quickAccess)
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