package io.github.armikas.mrlt;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;

import java.util.UUID;

public class HTXItem extends Item {
    public HTXItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        if (context.getLevel()
                .getBlockEntity(context.getClickedPos())
                instanceof HRXBlockEntity hrx) {

            // The client consumes the HRX interaction without opening the selector.
            // Binding changes and feedback remain server-authoritative.
            if (context.getLevel().isClientSide()) {
                return InteractionResult.SUCCESS;
            }

            ItemStack stack = context.getItemInHand();

            UUID existingReceiverId =
                    stack.get(ModDataComponents.BOUND_RECEIVER.get());

            if (existingReceiverId!= null) {
                UUID clickedReceiverId = hrx.getReceiverId();

                String message =
                        existingReceiverId.equals(clickedReceiverId)
                                ? "HTX already bound to this HRX"
                                : "HTX already bound to another HRX";

                if (context.getPlayer() instanceof Player player) {
                    player.displayClientMessage(
                            Component.literal(message),
                            true
                    );
                }

                return InteractionResult.SUCCESS;
            }

            UUID receiverId = hrx.getReceiverId();

            stack.set(
                    ModDataComponents.BOUND_RECEIVER.get(),
                    receiverId
            );

            stack.set(
                    ModDataComponents.HTX_CONFIGURATION.get(),
                    HTXConfiguration.createDefault()
            );

            if (context.getPlayer() instanceof Player player) {
                player.displayClientMessage(
                        Component.literal("HTX bound to HRX"),
                        true
                );
            }

            return InteractionResult.SUCCESS;
        }

        return super.useOn(context);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(
            @NotNull Level level,
            @NotNull Player player,
            @NotNull InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (!player.isShiftKeyDown() && level.isClientSide()) {
            // An unbound HTX has no destination to select.
            if (!stack.has(ModDataComponents.BOUND_RECEIVER.get())) {
                player.displayClientMessage(
                        Component.literal("HTX not bound"),
                        true
                );

                return InteractionResultHolder.success(stack);
            }

            Minecraft.getInstance()
                    .setScreen(new HTXSelectionScreen(hand));

            return InteractionResultHolder.success(stack);
        }

        if (player.isShiftKeyDown() && level.isClientSide()) {
            // Unbinding needs confirmation; the server performs it after the
            // player confirms (see MRLTNetworking.handleUnbind).
            if (stack.has(ModDataComponents.BOUND_RECEIVER.get())) {
                Minecraft.getInstance()
                        .setScreen(new HTXUnbindConfirmScreen(hand));

                return InteractionResultHolder.success(stack);
            }
        }

        return super.use(level, player, hand);
    }
    @Override
    public void appendHoverText(
            @NotNull ItemStack stack,
            @NotNull Item.TooltipContext context,
            @NotNull List<Component> tooltipComponents,
            @NotNull TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);

        boolean shiftDown = MRLTTooltips.shiftHeld();
        MRLTTooltips.addHoldForSummary(tooltipComponents, shiftDown);

        if (!shiftDown) {
            return;
        }

        MRLTTooltips.addBlank(tooltipComponents);
        MRLTTooltips.addSummary(tooltipComponents, "tooltip.mrlt.htx.summary");
        MRLTTooltips.addBlank(tooltipComponents);

        if (!stack.has(ModDataComponents.BOUND_RECEIVER.get())) {
            MRLTTooltips.addCondition(tooltipComponents, "tooltip.mrlt.htx.unbound.condition");
            MRLTTooltips.addBehaviour(tooltipComponents, "tooltip.mrlt.htx.unbound.behaviour");
            return;
        }

        MRLTTooltips.addCondition(tooltipComponents, "tooltip.mrlt.htx.bound.use.condition");
        MRLTTooltips.addBehaviour(tooltipComponents, "tooltip.mrlt.htx.bound.use.behaviour");
        MRLTTooltips.addCondition(tooltipComponents, "tooltip.mrlt.htx.bound.unbind.condition");
        MRLTTooltips.addBehaviour(tooltipComponents, "tooltip.mrlt.htx.bound.unbind.behaviour");

        MRLTTooltips.addCondition(tooltipComponents, "tooltip.mrlt.htx.selector.condition");
        MRLTTooltips.addBehaviour(tooltipComponents, "tooltip.mrlt.htx.selector.scroll");
        MRLTTooltips.addBehaviour(tooltipComponents, "tooltip.mrlt.htx.selector.send");
        MRLTTooltips.addBehaviour(tooltipComponents, "tooltip.mrlt.htx.selector.rename");
        MRLTTooltips.addBehaviour(tooltipComponents, "tooltip.mrlt.htx.selector.quick_assign");
        MRLTTooltips.addBehaviour(tooltipComponents, "tooltip.mrlt.htx.selector.quick_send");
    }
}