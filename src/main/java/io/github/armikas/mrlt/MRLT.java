package io.github.armikas.mrlt;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(MRLT.MODID)
public class MRLT {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "mrlt";
    // Create a Deferred Register to hold MRLT items
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredBlock<HRXBlock> HRX = BLOCKS.registerBlock(
            "hrx",
            HRXBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HRXBlockEntity>> HRX_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register(
                    "hrx",
                    () -> BlockEntityType.Builder.of(HRXBlockEntity::new, HRX.get()).build(null)
            );
    public static final DeferredItem<BlockItem> HRX_ITEM = ITEMS.registerSimpleBlockItem("hrx", HRX);
    public static final DeferredItem<HTXItem> HTX =
            ITEMS.registerItem("htx", HTXItem::new, new Item.Properties().stacksTo(1));

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // NeoForge provides the mod event bus when constructing the mod.
    public MRLT(IEventBus modEventBus) {

        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        BLOCKS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        modEventBus.addListener(MRLTNetworking::register);
        modEventBus.addListener(this::addCreative);
        // Game event (not mod bus): fires when a world is closed or the server stops.
        NeoForge.EVENT_BUS.addListener(this::onServerStopped);
    }
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(HTX);
            event.accept(HRX_ITEM);
        }
    }
    private void onServerStopped(ServerStoppedEvent event) {
        ReceiverRegistry.clear();
        MRLTNetworking.clearCooldowns();
    }
}
