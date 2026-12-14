package io.github.armikas.mrlt;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class HRXBlock extends Block implements EntityBlock {

    public HRXBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(
            @NotNull BlockPos pos,
            @NotNull BlockState state) {
        return new HRXBlockEntity(pos, state);
    }

    @Override
    protected int getSignal(
            @NotNull BlockState state,
            @NotNull BlockGetter level,
            @NotNull BlockPos pos,
            @NotNull Direction direction) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof HRXBlockEntity hrx) {
            return hrx.getOutputLevel();
        }
        return 0;
    }

    @Override
    protected void tick(
            @NotNull BlockState state,
            @NotNull ServerLevel level,
            @NotNull BlockPos pos,
            @NotNull RandomSource random) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof HRXBlockEntity hrx) {
            hrx.resetOutput();
        }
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
        MRLTTooltips.addSummary(tooltipComponents, "tooltip.mrlt.hrx.summary");
        MRLTTooltips.addBlank(tooltipComponents);

        MRLTTooltips.addCondition(tooltipComponents, "tooltip.mrlt.hrx.bind.condition");
        MRLTTooltips.addBehaviour(tooltipComponents, "tooltip.mrlt.hrx.bind.behaviour");

        // Plain grey note: MRLT does not load chunks itself.
        MRLTTooltips.addBlank(tooltipComponents);
        MRLTTooltips.addCondition(tooltipComponents, "tooltip.mrlt.hrx.loaded");
    }
}