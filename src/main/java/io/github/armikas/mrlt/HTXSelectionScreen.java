package io.github.armikas.mrlt;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.world.InteractionHand;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.Minecraft;

public class HTXSelectionScreen extends Screen {

    private static final int NO_SELECTION = 0;
    private static final int MIN_SIGNAL_LEVEL = 1;
    private static final int MAX_SIGNAL_LEVEL = 14;
    private int selectedLevel = NO_SELECTION;
    private final InteractionHand hand;

    public HTXSelectionScreen(InteractionHand hand) {
        super(Component.literal("HTX Destination Selector"));
        this.hand = hand;
    }
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY < 0) {
            selectedLevel = Math.min(selectedLevel + 1, MAX_SIGNAL_LEVEL);
        } else if (scrollY > 0) {
            selectedLevel = Math.max(selectedLevel - 1, NO_SELECTION);
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0
                && selectedLevel >= MIN_SIGNAL_LEVEL
                && selectedLevel <= MAX_SIGNAL_LEVEL) {

            PacketDistributor.sendToServer(
                    new HTXTransmitPayload(
                            selectedLevel,
                            hand == InteractionHand.OFF_HAND
                    )
            );
            this.onClose();

            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(
            @NotNull GuiGraphics guiGraphics,
            int mouseX,
            int mouseY,
            float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        String text = selectedLevel == NO_SELECTION
                ? "Select destination"
                : "Destination level: " + selectedLevel;

        guiGraphics.drawCenteredString(
                this.font,
                text,
                this.width / 2,
                this.height / 2,
                0xFFFFFF
        );

        String label = currentChannelLabel();

        if (label != null) {
            guiGraphics.drawCenteredString(
                    this.font,
                    label,
                    this.width / 2,
                    this.height / 2 + 14,
                    0xAAAAAA
            );
        }
    }

    private String currentChannelLabel() {
        if (selectedLevel == NO_SELECTION) {
            return null;
        }

        var player = Minecraft.getInstance().player;

        if (player == null) {
            return null;
        }

        HTXConfiguration configuration = player
                .getItemInHand(hand)
                .get(ModDataComponents.HTX_CONFIGURATION.get());

        if (configuration == null) {
            return null;
        }

        return configuration.channelLabel(selectedLevel);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {

        if (keyCode == GLFW.GLFW_KEY_SPACE) {
            // Consume Space while the selector is open.
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {

        if (keyCode == GLFW.GLFW_KEY_SPACE) {

            // Emergency transmission: redstone level 15.
            PacketDistributor.sendToServer(
                    new HTXTransmitPayload(
                            15,
                            hand == InteractionHand.OFF_HAND
                    )
            );

            this.onClose();
            return true;
        }

        return super.keyReleased(keyCode, scanCode, modifiers);
    }

}