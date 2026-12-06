package io.github.armikas.mrlt;

import net.minecraft.world.item.Item;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;

public class HTXItem extends Item {

    public HTXItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!context.getLevel().isClientSide()
                && context.getLevel().getBlockEntity(context.getClickedPos()) instanceof HRXBlockEntity hrx) {

            ItemStack stack = context.getItemInHand();

            if (stack.has(ModDataComponents.BOUND_RECEIVER.get())) {
                context.getPlayer().displayClientMessage(
                        Component.literal("HTX is already bound. Unbind it first."),
                        true
                );

                return InteractionResult.SUCCESS;
            }

            UUID receiverId = hrx.getReceiverId();
            stack.set(ModDataComponents.BOUND_RECEIVER.get(), receiverId);

            context.getPlayer().displayClientMessage(
                    Component.literal("HTX bound to HRX"),
                    true
            );
            return InteractionResult.SUCCESS;
        }
        return super.useOn(context);
    }
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!player.isShiftKeyDown()
                && !level.isClientSide()
                && stack.has(ModDataComponents.BOUND_RECEIVER.get())) {

            UUID receiverId = stack.get(ModDataComponents.BOUND_RECEIVER.get());
            HRXBlockEntity receiver = ReceiverRegistry.get(receiverId);

            if (receiver != null) {
                receiver.receiveSignal(7);
            }
        }

        if (player.isShiftKeyDown() && !level.isClientSide()) {

            if (stack.has(ModDataComponents.BOUND_RECEIVER.get())) {
                stack.remove(ModDataComponents.BOUND_RECEIVER.get());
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
