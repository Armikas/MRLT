package io.github.armikas.mrlt;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public record HTXTransmitPayload(int signalLevel, boolean offHand, boolean quickAccess) implements CustomPacketPayload {

    public static final Type<HTXTransmitPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(MRLT.MODID, "htx_transmit"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HTXTransmitPayload> STREAM_CODEC =
            StreamCodec.composite(
                    net.minecraft.network.codec.ByteBufCodecs.VAR_INT,
                    HTXTransmitPayload::signalLevel,
                    net.minecraft.network.codec.ByteBufCodecs.BOOL,
                    HTXTransmitPayload::offHand,
                    net.minecraft.network.codec.ByteBufCodecs.BOOL,
                    HTXTransmitPayload::quickAccess,
                    HTXTransmitPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
