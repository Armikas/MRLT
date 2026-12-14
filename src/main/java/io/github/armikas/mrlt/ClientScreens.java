package io.github.armikas.mrlt;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

// Client-only helpers that open MRLT screens.
// Call these only when level.isClientSide() is true. Keeping them in their own
// class stops a dedicated server from loading client-only classes (Minecraft,
// Screen) when it loads HTXItem.
public final class ClientScreens {

    private ClientScreens() {
    }

    public static void openSelector(InteractionHand hand) {
        Minecraft.getInstance().setScreen(new HTXSelectionScreen(hand));
    }

    public static void openUnbindConfirm(InteractionHand hand) {
        Minecraft.getInstance().setScreen(new HTXUnbindConfirmScreen(hand));
    }
}