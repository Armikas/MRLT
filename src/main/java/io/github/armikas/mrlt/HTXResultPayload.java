package io.github.armikas.mrlt;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record HTXResultPayload(
        int result,
        int signalLevel,
        int cooldownTicks,
        boolean quickAccess
) implements CustomPacketPayload {

    // Result codes sent from the server. The screen decides the wording.
    public static final int DELIVERED = 0;
    public static final int RECEIVER_UNAVAILABLE = 1;
    public static final int NOT_BOUND = 2;
    public static final int COOLDOWN = 3;
    public static final int REJECTED = 4;

    public static final Type<HTXResultPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(MRLT.MODID, "htx_result"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HTXResultPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    HTXResultPayload::result,
                    ByteBufCodecs.VAR_INT,
                    HTXResultPayload::signalLevel,
                    ByteBufCodecs.VAR_INT,
                    HTXResultPayload::cooldownTicks,
                    ByteBufCodecs.BOOL,
                    HTXResultPayload::quickAccess,
                    HTXResultPayload::new
            );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}