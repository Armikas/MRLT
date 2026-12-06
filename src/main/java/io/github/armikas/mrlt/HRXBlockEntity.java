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
}