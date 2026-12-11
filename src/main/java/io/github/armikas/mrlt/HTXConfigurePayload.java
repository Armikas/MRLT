package io.github.armikas.mrlt;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record HTXConfigurePayload(int channel, String label, boolean offHand)
        implements CustomPacketPayload {

    public static final Type<HTXConfigurePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(MRLT.MODID, "htx_configure"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HTXConfigurePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    HTXConfigurePayload::channel,
                    ByteBufCodecs.stringUtf8(HTXConfiguration.MAX_LABEL_LENGTH),
                    HTXConfigurePayload::label,
                    ByteBufCodecs.BOOL,
                    HTXConfigurePayload::offHand,
                    HTXConfigurePayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}