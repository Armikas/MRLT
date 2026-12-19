package io.github.armikas.mrlt;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

public class HTXUnbindConfirmScreen extends Screen {

    private static final int BUTTON_WIDTH = 100;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 10;

    private final InteractionHand hand;

    public HTXUnbindConfirmScreen(InteractionHand hand) {
        super(Component.translatable("screen.mrlt.unbind.title"));
        this.hand = hand;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int buttonY = this.height / 2 + 10;

        // Cancel is on the left; the destructive action is on the right.
        addRenderableWidget(
                Button.builder(
                                Component.translatable("gui.cancel"),
                                button -> this.onClose()
                        )
                        .bounds(
                                centerX - BUTTON_GAP / 2 - BUTTON_WIDTH,
                                buttonY,
                                BUTTON_WIDTH,
                                BUTTON_HEIGHT
                        )
                        .build()
        );

        addRenderableWidget(
                Button.builder(
                                Component.translatable("screen.mrlt.unbind.confirm"),
                                button -> confirm()
                        )
                        .bounds(
                                centerX + BUTTON_GAP / 2,
                                buttonY,
                                BUTTON_WIDTH,
                                BUTTON_HEIGHT
                        )
                        .build()
        );
    }

    @Override
    public void render(
            @NotNull GuiGraphics guiGraphics,
            int mouseX,
            int mouseY,
            float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;

        guiGraphics.drawCenteredString(
                this.font,
                Component.translatable("screen.mrlt.unbind.question"),
                centerX,
                this.height / 2 - 24,
                0xFFFFFF
        );

        guiGraphics.drawCenteredString(
                this.font,
                Component.translatable("screen.mrlt.unbind.warning"),
                centerX,
                this.height / 2 - 10,
                0xAAAAAA
        );
    }

    private void confirm() {
        // The server validates the held HTX and performs the unbinding.
        PacketDistributor.sendToServer(
                new HTXUnbindPayload(hand == InteractionHand.OFF_HAND)
        );

        this.onClose();
    }
}