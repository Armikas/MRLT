package io.github.armikas.mrlt;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record HTXUnbindPayload(boolean offHand)
        implements CustomPacketPayload {

    public static final Type<HTXUnbindPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(MRLT.MODID, "htx_unbind"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HTXUnbindPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL,
                    HTXUnbindPayload::offHand,
                    HTXUnbindPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}