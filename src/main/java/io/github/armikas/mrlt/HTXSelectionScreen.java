package io.github.armikas.mrlt;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;

public class HTXSelectionScreen extends Screen {

    private static final int NO_SELECTION = 0;
    private static final int MIN_SIGNAL_LEVEL = 1;
    private static final int MAX_SIGNAL_LEVEL = 14;
    private int selectedLevel = NO_SELECTION;


    public HTXSelectionScreen() {
        super(Component.literal("HTX Destination Selector"));
    }
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY > 0) {
            selectedLevel = Math.min(selectedLevel + 1, MAX_SIGNAL_LEVEL);
        } else if (scrollY < 0) {
            selectedLevel = Math.max(selectedLevel - 1, NO_SELECTION);
        }

        return true;
    }
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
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
    }
}