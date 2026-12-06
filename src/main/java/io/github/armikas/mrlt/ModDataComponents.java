package io.github.armikas.mrlt;

import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.UUID;

public class ModDataComponents {

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MRLT.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> BOUND_RECEIVER =
            DATA_COMPONENTS.registerComponentType(
                    "bound_receiver",
                    builder -> builder.persistent(Codec.STRING.xmap(UUID::fromString, UUID::toString))
            );

}