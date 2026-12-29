package jp.apple.appleextended;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

/** AppleExtended (1.12.2) 独自のブロックとアイテム。登録名は本家と同じ。 */
public final class AppleExtended {
    private static final DeferredRegister<Block> ARSE_BLOCKS = DeferredRegister.create(Registries.BLOCK, "arse");
    private static final DeferredRegister<Item> ARSE_ITEMS = DeferredRegister.create(Registries.ITEM, "arse");
    private static final DeferredRegister<BlockEntityType<?>> ARSE_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "arse");
    private static final DeferredRegister<Block> ARTPE_BLOCKS = DeferredRegister.create(Registries.BLOCK, "artpe");
    private static final DeferredRegister<Item> ARTPE_ITEMS = DeferredRegister.create(Registries.ITEM, "artpe");
    private static final DeferredRegister<BlockEntityType<?>> ARTPE_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "artpe");
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, "appleextended");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "appleextended");
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "appleextended");
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "appleextended");

    public static final DeferredHolder<Block, SounderBlock> SOUNDER = ARSE_BLOCKS.register("sounder",
        () -> new SounderBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE)));
    public static final DeferredHolder<Block, SoundRemoverBlock> SOUND_REMOVER = ARSE_BLOCKS.register("sound_remover",
        () -> new SoundRemoverBlock(metal()));
    public static final DeferredHolder<Block, TrainPlacerBlock> TRAIN_PLACER = ARTPE_BLOCKS.register("trainplacerblock",
        () -> new TrainPlacerBlock(metal()));
    public static final DeferredHolder<Block, TrainModelBlock> TRAIN_MODEL = BLOCKS.register("train_model_block",
        () -> new TrainModelBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noOcclusion()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SounderBlockEntity>> SOUNDER_ENTITY =
        ARSE_ENTITIES.register("sounder", () -> BlockEntityType.Builder.of(SounderBlockEntity::new, SOUNDER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoundRemoverBlockEntity>> SOUND_REMOVER_ENTITY =
        ARSE_ENTITIES.register("sound_remover", () -> BlockEntityType.Builder.of(SoundRemoverBlockEntity::new, SOUND_REMOVER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrainPlacerBlockEntity>> TRAIN_PLACER_ENTITY =
        ARTPE_ENTITIES.register("trainplacerblock", () -> BlockEntityType.Builder.of(TrainPlacerBlockEntity::new, TRAIN_PLACER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrainModelBlockEntity>> TRAIN_MODEL_ENTITY =
        ENTITIES.register("train_model_block", () -> BlockEntityType.Builder.of(TrainModelBlockEntity::new, TRAIN_MODEL.get()).build(null));

    public static final Supplier<Item> SOUNDER_ITEM = ARSE_ITEMS.register("sounder", () -> new BlockItem(SOUNDER.get(), new Item.Properties()));
    public static final Supplier<Item> SOUND_REMOVER_ITEM = ARSE_ITEMS.register("sound_remover", () -> new BlockItem(SOUND_REMOVER.get(), new Item.Properties()));
    public static final Supplier<Item> TRAIN_PLACER_ITEM = ARTPE_ITEMS.register("trainplacerblock", () -> new BlockItem(TRAIN_PLACER.get(), new Item.Properties()));
    public static final Supplier<FormationItem> FORMATION_ITEM = ARTPE_ITEMS.register("artpe_train", () -> new FormationItem(new Item.Properties().stacksTo(1)));
    public static final Supplier<Item> TRAIN_MODEL_ITEM = ITEMS.register("train_model_block", () -> new TrainModelItem(TRAIN_MODEL.get(), new Item.Properties()));

    static {
        TABS.register("applelib_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.appleextended"))
            .icon(() -> TRAIN_PLACER_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(SOUNDER_ITEM.get());
                output.accept(SOUND_REMOVER_ITEM.get());
                output.accept(TRAIN_PLACER_ITEM.get());
                output.accept(TRAIN_MODEL_ITEM.get());
            })
            .build());
    }

    private AppleExtended() {
    }

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F).sound(SoundType.METAL);
    }

    public static void register(IEventBus modEventBus) {
        for (DeferredRegister<?> register : List.of(ARSE_BLOCKS, ARSE_ITEMS, ARSE_ENTITIES, ARTPE_BLOCKS, ARTPE_ITEMS,
                ARTPE_ENTITIES, BLOCKS, ITEMS, ENTITIES, TABS)) {
            register.register(modEventBus);
        }
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event -> {
            PayloadRegistrar registrar = event.registrar("1");
            registrar.playToServer(SounderPayload.TYPE, SounderPayload.STREAM_CODEC, SounderPayload::handle);
            registrar.playToServer(TrainPlacerPayload.TYPE, TrainPlacerPayload.STREAM_CODEC, TrainPlacerPayload::handle);
            registrar.playToServer(TrainModelPayload.TYPE, TrainModelPayload.STREAM_CODEC, TrainModelPayload::handle);
            registrar.playToClient(TrainLoopSoundPayload.TYPE, TrainLoopSoundPayload.STREAM_CODEC, TrainLoopSoundPayload::handle);
        });
    }

    /** 画面から届いた変更を受け付けてよい距離か */
    static boolean canEdit(net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos pos) {
        return player.level().isLoaded(pos) && player.canInteractWithBlock(pos, 4.0D);
    }
}
