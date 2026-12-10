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

        if (player.isShiftKeyDown() &&!level.isClientSide()) {
            if (stack.has(ModDataComponents.BOUND_RECEIVER.get())) {
                stack.remove(
                        ModDataComponents.BOUND_RECEIVER.get()
                );

                stack.remove(
                        ModDataComponents.HTX_CONFIGURATION.get()
                );

                player.displayClientMessage(
                        Component.literal("HTX unbound"),
                        true
                );

                return InteractionResultHolder.success(stack);
            }
        }

        return super.use(level, player, hand);
    }
}