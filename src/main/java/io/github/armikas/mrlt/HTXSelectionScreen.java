package io.github.armikas.mrlt;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.systems.RenderSystem;

public class HTXSelectionScreen extends Screen {

    private static final int NO_SELECTION = 0;
    private static final int MIN_SIGNAL_LEVEL = 1;
    private static final int MAX_SIGNAL_LEVEL = 15;
    private static final int LINE_HEIGHT = 10;
    private static final int HEADER_HEIGHT = 14;
    private static final int HIGHLIGHT_HALF_WIDTH = 84;
    // How long a result stays in the status line. Independent of the cooldown length.
    private static final int FEEDBACK_DURATION_TICKS = 40;
    private static final ResourceLocation PANEL_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(MRLT.MODID, "textures/gui/htx_selector.png");
    private static final int PANEL_WIDTH = 196;
    private static final int PANEL_HEIGHT = 242;
    private static final int PANEL_TEXTURE_SIZE = 256;
    // The panel's top edge (antenna tip) sits this far above listTop().
    private static final int PANEL_TOP_OFFSET = 44;
    // Widest HTX name that fits inside the screen (176 px) with a small margin.
    private static final int NAME_MAX_WIDTH = 168;

    private int selectedLevel = NO_SELECTION;
    private final InteractionHand hand;

    // Label editing state. labelBox is null while no label is being edited.
    private EditBox labelBox;
    private int editingChannel = NO_SELECTION;

    // True only if this screen saw the Space key being pressed.
    private boolean spaceArmed = false;
    // The last result that existed when this screen opened; it is never shown,
    // so an old result from an earlier session cannot appear as new feedback.
    private final HTXResultPayload resultAtOpen = HTXResultClient.lastResult();

    public HTXSelectionScreen(InteractionHand hand) {
        super(Component.translatable("screen.mrlt.selector.title"));
        this.hand = hand;
    }
    @Override
    public boolean isPauseScreen() {
        // Keep the world running while the selector is open (matters in singleplayer).
        return false;
    }
    @Override
    public void renderBackground(
            @NotNull GuiGraphics guiGraphics,
            int mouseX,
            int mouseY,
            float partialTick) {

        // Blending lets the screen's alpha (≈90%) show the world through it.
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // The HTX panel goes behind the text and the label edit box.
        guiGraphics.blit(
                PANEL_TEXTURE,
                (this.width - PANEL_WIDTH) / 2,
                listTop() - PANEL_TOP_OFFSET,
                0, 0,
                PANEL_WIDTH, PANEL_HEIGHT,
                PANEL_TEXTURE_SIZE, PANEL_TEXTURE_SIZE
        );

        RenderSystem.disableBlend();
        // Edit bar behind the label text box: highlight plus a cyan underline.
        if (labelBox != null) {
            int centerX = this.width / 2;
            int y = lineY(editingChannel);

            guiGraphics.fill(
                    centerX - HIGHLIGHT_HALF_WIDTH, y - 1,
                    centerX + HIGHLIGHT_HALF_WIDTH, y + LINE_HEIGHT - 1,
                    0x55FFFFFF
            );
            guiGraphics.fill(
                    centerX - HIGHLIGHT_HALF_WIDTH, y + LINE_HEIGHT - 1,
                    centerX + HIGHLIGHT_HALF_WIDTH, y + LINE_HEIGHT,
                    0xFF55FFFF
            );
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (labelBox != null) {
            return true;
        }

        if (scrollY < 0) {
            // Scroll down: next channel; after the last one, wrap to the first.
            // From "no selection" (0) this lands on channel 1.
            selectedLevel = selectedLevel >= MAX_SIGNAL_LEVEL
                    ? MIN_SIGNAL_LEVEL
                    : selectedLevel + 1;
        } else if (scrollY > 0) {
            // Scroll up: previous channel; before the first one, wrap to the last.
            // From "no selection" (0) this lands on channel 15.
            selectedLevel = selectedLevel <= MIN_SIGNAL_LEVEL
                    ? MAX_SIGNAL_LEVEL
                    : selectedLevel - 1;
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // While editing a label, clicks only go to the text box; never transmit.
        if (labelBox != null) {
            // Left-click outside the edit box saves the label (and never transmits).
            if (button == 0 && !labelBox.isMouseOver(mouseX, mouseY)) {
                saveEdit();
                return true;
            }
            super.mouseClicked(mouseX, mouseY, button);
            return true;
        }

        boolean channelSelected = selectedLevel >= MIN_SIGNAL_LEVEL
                && selectedLevel <= MAX_SIGNAL_LEVEL;

        if (button == 1) {
            // Edit / Quick Access assignment only when pointing at the highlighted row.
            if (channelSelected && isOverSelectedRow(mouseX, mouseY)) {
                if (hasShiftDown()) {
                    assignQuickAccess(selectedLevel);
                } else {
                    startEditing(selectedLevel);
                }
            } else {
                // Right-click anywhere else closes the selector.
                this.onClose();
            }
            return true;
        }

        if (button == 0 && channelSelected) {
            PacketDistributor.sendToServer(
                    new HTXTransmitPayload(
                            selectedLevel,
                            hand == InteractionHand.OFF_HAND,
                            false
                    )
            );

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

        HTXConfiguration configuration = currentConfiguration();

        int centerX = this.width / 2;

        Component header = selectedLevel == NO_SELECTION
                ? Component.translatable("screen.mrlt.selector.select_channel")
                : Component.translatable("screen.mrlt.selector.redstone_level", selectedLevel);

        guiGraphics.drawCenteredString(
                this.font,
                header,
                centerX,
                listTop(),
                0xFFFFFF
        );

        var player = Minecraft.getInstance().player;

        if (player != null) {
            String name = player.getItemInHand(hand).getHoverName().getString();

            // Long anvil names are cut to fit the screen and end with "...".
            if (this.font.width(name) > NAME_MAX_WIDTH) {
                name = this.font.plainSubstrByWidth(
                        name, NAME_MAX_WIDTH - this.font.width("...")) + "...";
            }

            guiGraphics.drawCenteredString(
                    this.font,
                    Component.literal(name)
                            .withStyle(net.minecraft.ChatFormatting.UNDERLINE),
                    centerX,
                    listTop() - LINE_HEIGHT - 4,
                    0x55FFFF
            );
        }

        for (int channel = 1;
             channel <= HTXConfiguration.CHANNEL_COUNT;
             channel++) {

            // The text box is drawn on this line while it is being edited.
            if (channel == editingChannel) {
                continue;
            }

            String label = configuration != null
                    ? configuration.channelLabel(channel)
                    : Component.translatable("screen.mrlt.selector.default_label", channel).getString();

            boolean selected = channel == selectedLevel;
            int y = lineY(channel);

            if (selected) {
                guiGraphics.fill(
                        centerX - HIGHLIGHT_HALF_WIDTH,
                        y - 1,
                        centerX + HIGHLIGHT_HALF_WIDTH,
                        y + LINE_HEIGHT - 1,
                        0x55FFFFFF
                );
            }
            if (configuration != null
                    && configuration.quickAccessChannel() == channel) {
                int labelWidth = this.font.width(label);

                guiGraphics.drawString(
                        this.font,
                        "#",
                        centerX - labelWidth / 2
                                - this.font.width("#")
                                - this.font.width(" "),
                        y,
                        0xFFAA00
                );
            }
            guiGraphics.drawCenteredString(
                    this.font,
                    label,
                    centerX,
                    y,
                    selected ? 0xFFFF55 : 0xAAAAAA
            );
        }

        // Once per frame, after the channel list.
        drawStatus(guiGraphics, centerX);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {

        if (labelBox != null) {
            if (keyCode == GLFW.GLFW_KEY_ENTER
                    || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                saveEdit();
                return true;
            }

            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                // Cancel the edit only; the selector stays open.
                stopEditing();
                return true;
            }

            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        if (keyCode == GLFW.GLFW_KEY_SPACE) {
            // Consume Space while the selector is open and remember the press.
            spaceArmed = true;
            return true;
        }

        // The Inventory key (E by default) closes the selector, like vanilla containers.
        if (this.minecraft != null
                && this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {

        if (labelBox != null) {
            return super.keyReleased(keyCode, scanCode, modifiers);
        }

        if (keyCode == GLFW.GLFW_KEY_SPACE) {

            // Quick Access: only if this screen saw the Space press.
            if (spaceArmed) {
                spaceArmed = false;

                HTXConfiguration configuration = currentConfiguration();

                int quickAccessChannel = configuration != null
                        ? configuration.quickAccessChannel()
                        : HTXConfiguration.DEFAULT_QUICK_ACCESS_CHANNEL;

                PacketDistributor.sendToServer(
                        new HTXTransmitPayload(
                                quickAccessChannel,
                                hand == InteractionHand.OFF_HAND,
                                true
                        )
                );

            }

            return true;
        }

        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    private HTXConfiguration currentConfiguration() {
        var player = Minecraft.getInstance().player;

        if (player == null) {
            return null;
        }

        return player
                .getItemInHand(hand)
                .get(ModDataComponents.HTX_CONFIGURATION.get());
    }

    private int listTop() {
        int totalHeight = HEADER_HEIGHT
                + HTXConfiguration.CHANNEL_COUNT * LINE_HEIGHT;
        return (this.height - totalHeight) / 2;
    }

    private int lineY(int channel) {
        return listTop() + HEADER_HEIGHT + (channel - 1) * LINE_HEIGHT;
    }

    private int statusY() {
        // One line below the last channel row, with a small gap.
        return lineY(HTXConfiguration.CHANNEL_COUNT) + LINE_HEIGHT + 4;
    }

    private void drawStatus(GuiGraphics guiGraphics, int centerX) {
        HTXResultPayload result = HTXResultClient.lastResult();

        // Nothing received since this screen opened: leave the line empty.
        if (result == null || result == resultAtOpen) {
            return;
        }

        var level = Minecraft.getInstance().level;

        if (level == null) {
            return;
        }

        long now = level.getGameTime();
        long age = now - HTXResultClient.receivedAtTick();

        // Feedback has expired: leave the status line empty.
        if (age >= FEEDBACK_DURATION_TICKS) {
            return;
        }

        Component text;
        int color;

        switch (result.result()) {
            case HTXResultPayload.DELIVERED -> {
                text = Component.translatable("status.mrlt.delivered", result.signalLevel());
                color = 0x55FF55;
            }
            case HTXResultPayload.RECEIVER_UNAVAILABLE -> {
                text = Component.translatable("status.mrlt.receiver_unavailable");
                color = 0xFF5555;
            }
            case HTXResultPayload.NOT_BOUND -> {
                text = Component.translatable("status.mrlt.not_bound");
                color = 0xFF5555;
            }
            case HTXResultPayload.COOLDOWN -> {
                text = Component.translatable("status.mrlt.cooldown");
                color = 0xFFAA00;
            }
            default -> {
                text = Component.translatable("status.mrlt.rejected");
                color = 0xFF5555;
            }
        }

        guiGraphics.drawCenteredString(this.font, text, centerX, statusY(), color);
    }

    private boolean isOverSelectedRow(double mouseX, double mouseY) {
        if (selectedLevel < MIN_SIGNAL_LEVEL || selectedLevel > MAX_SIGNAL_LEVEL) {
            return false;
        }

        int centerX = this.width / 2;
        int top = lineY(selectedLevel) - 1; // same area as the drawn highlight bar

        return mouseX >= centerX - HIGHLIGHT_HALF_WIDTH
                && mouseX < centerX + HIGHLIGHT_HALF_WIDTH
                && mouseY >= top
                && mouseY < top + LINE_HEIGHT;
    }

    private void startEditing(int channel) {
        HTXConfiguration configuration = currentConfiguration();

        String current = configuration != null
                ? configuration.channelLabel(channel)
                : Component.translatable("screen.mrlt.selector.default_label", channel).getString();

        spaceArmed = false;
        editingChannel = channel;

        int centerX = this.width / 2;

        labelBox = new EditBox(
                this.font,
                centerX - HIGHLIGHT_HALF_WIDTH + 4,
                lineY(channel),
                HIGHLIGHT_HALF_WIDTH * 2 - 8,
                LINE_HEIGHT,
                Component.translatable("screen.mrlt.selector.label_box")
        );
        // No vanilla frame; the edit bar is drawn in renderBackground instead.
        labelBox.setBordered(false);
        labelBox.setTextColor(0xFFFF55);
        labelBox.setMaxLength(HTXConfiguration.MAX_LABEL_LENGTH);
        labelBox.setValue(current);

        addRenderableWidget(labelBox);
        setFocused(labelBox);
        labelBox.setFocused(true);
    }

    private void saveEdit() {
        // The server validates the label and saves it on the held HTX.
        PacketDistributor.sendToServer(
                new HTXConfigurePayload(
                        editingChannel,
                        labelBox.getValue(),
                        hand == InteractionHand.OFF_HAND
                )
        );

        // Client-side preview only; the server's saved copy is authoritative.
        var player = Minecraft.getInstance().player;

        if (player != null) {
            var stack = player.getItemInHand(hand);

            HTXConfiguration configuration =
                    stack.get(ModDataComponents.HTX_CONFIGURATION.get());

            if (configuration == null) {
                configuration = HTXConfiguration.createDefault();
            }

            String label = labelBox.getValue().trim();

            if (label.isEmpty()) {
                label = "Channel " + editingChannel;
            }

            stack.set(
                    ModDataComponents.HTX_CONFIGURATION.get(),
                    configuration.withChannelLabel(editingChannel, label)
            );
        }

        stopEditing();
    }
    private void assignQuickAccess(int channel) {
        // The server validates and saves the assignment on the held HTX.
        PacketDistributor.sendToServer(
                new HTXQuickAccessPayload(
                        channel,
                        hand == InteractionHand.OFF_HAND
                )
        );

        // Client-side preview only; the server's saved copy is authoritative.
        var player = Minecraft.getInstance().player;

        if (player != null) {
            var stack = player.getItemInHand(hand);

            HTXConfiguration configuration =
                    stack.get(ModDataComponents.HTX_CONFIGURATION.get());

            if (configuration != null) {
                stack.set(
                        ModDataComponents.HTX_CONFIGURATION.get(),
                        configuration.withQuickAccessChannel(channel)
                );
            }
        }
    }
    private void stopEditing() {
        if (labelBox != null) {
            removeWidget(labelBox);
        }

        labelBox = null;
        editingChannel = NO_SELECTION;
        setFocused(null);
    }
}