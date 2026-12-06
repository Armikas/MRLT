package io.github.armikas.mrlt;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

public class HRXBlockEntity extends BlockEntity {

    private static final String RECEIVER_ID_TAG = "ReceiverId";
    private UUID receiverId = UUID.randomUUID();
    private int outputLevel = 0;
    private static final int PULSE_DURATION_TICKS = 10;


    public HRXBlockEntity(BlockPos pos, BlockState state) {
        super(MRLT.HRX_BLOCK_ENTITY.get(), pos, state);
    }
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putUUID(RECEIVER_ID_TAG, receiverId);
    }
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        if (tag.hasUUID(RECEIVER_ID_TAG)) {
            receiverId = tag.getUUID(RECEIVER_ID_TAG);
        }
    }
    public UUID getReceiverId() {
        return receiverId;
    }
    public int getOutputLevel() {
        return outputLevel;
    }
    public void receiveSignal(int level) {
        outputLevel = level;
        if (this.level != null) {
            this.level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        }
        if (this.level != null) {
            this.level.scheduleTick(
                    worldPosition,
                    getBlockState().getBlock(),
                    PULSE_DURATION_TICKS
            );
        }
        MRLT.LOGGER.info("HRX {} received test signal level {}", receiverId, level);
    }
    public void resetOutput() {
        outputLevel = 0;

        if (this.level != null) {
            this.level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        }
    }
    @Override
    public void onLoad() {
        super.onLoad();

        if (level != null && !level.isClientSide()) {
            ReceiverRegistry.register(receiverId, this);
        }
    }
    @Override
    public void setRemoved() {
        if (level != null && !level.isClientSide()) {
            ReceiverRegistry.unregister(receiverId, this);
        }

        super.setRemoved();
    }
}