package io.github.armikas.mrlt;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.List;

// Builds Create-style tooltips. All text comes from the language file (keys in
// en_us.json), so translations only need a new language file.
// Client-side only: tooltips are never built on a dedicated server.
public final class MRLTTooltips {

    // Create's tooltip colours, sampled from its tooltips in-game.
    private static final int SUMMARY_COLOR = 0xC7954B;
    private static final int BEHAVIOUR_COLOR = 0xEEDA78;

    private MRLTTooltips() {
    }

    public static boolean shiftHeld() {
        return Screen.hasShiftDown();
    }

    // "Hold [Shift] for Summary". Always shown; [Shift] turns white while it is held.
    public static void addHoldForSummary(List<Component> tooltip, boolean shiftDown) {
        tooltip.add(
                Component.translatable(
                        "tooltip.mrlt.hold_for_summary",
                        Component.translatable("tooltip.mrlt.shift_key")
                                .withStyle(shiftDown ? ChatFormatting.WHITE : ChatFormatting.GRAY)
                ).withStyle(ChatFormatting.DARK_GRAY)
        );
    }

    public static void addBlank(List<Component> tooltip) {
        tooltip.add(Component.empty());
    }

    // The description line.
    public static void addSummary(List<Component> tooltip, String key) {
        tooltip.add(
                Component.translatable(key)
                        .withStyle(Style.EMPTY.withColor(SUMMARY_COLOR))
        );
    }

    // A grey "When ...:" line.
    public static void addCondition(List<Component> tooltip, String key) {
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }

    // An indented line describing what happens.
    public static void addBehaviour(List<Component> tooltip, String key) {
        tooltip.add(
                Component.literal(" ")
                        .append(Component.translatable(key))
                        .withStyle(Style.EMPTY.withColor(BEHAVIOUR_COLOR))
        );
    }
}