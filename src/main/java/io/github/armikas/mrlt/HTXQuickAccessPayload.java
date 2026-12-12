package io.github.armikas.mrlt;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record HTXQuickAccessPayload(int channel, boolean offHand)
        implements CustomPacketPayload {

    public static final Type<HTXQuickAccessPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(MRLT.MODID, "htx_quick_access"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HTXQuickAccessPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    HTXQuickAccessPayload::channel,
                    ByteBufCodecs.BOOL,
                    HTXQuickAccessPayload::offHand,
                    HTXQuickAccessPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}