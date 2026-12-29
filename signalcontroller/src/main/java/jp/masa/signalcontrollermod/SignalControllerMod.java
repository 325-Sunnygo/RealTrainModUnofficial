package jp.masa.signalcontrollermod;

import jp.masa.signalcontrollermod.network.SignalControllerPayload;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** SignalControllerMod (masa300) の 1.21.1 移植。RTMU のアドオンとして単体の jar で配布する。 */
@Mod(SignalControllerMod.MODID)
public final class SignalControllerMod {
    public static final String MODID = "signalcontrollermod";
    /** RTMU 本体に内蔵されていた頃の名前空間 */
    private static final String FORMER_NAMESPACE = "realtrainmodunofficial";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredBlock<SignalController> SIGNAL_CONTROLLER = BLOCKS.register("signal_controller",
            () -> new SignalController(BlockBehaviour.Properties.of()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntitySignalController>> SIGNAL_CONTROLLER_ENTITY =
            BLOCK_ENTITIES.register("signal_controller", () -> BlockEntityType.Builder.of(
                    TileEntitySignalController::new, SIGNAL_CONTROLLER.get()).build(null));

    public static final DeferredItem<BlockItem> SIGNAL_CONTROLLER_ITEM = ITEMS.register("signal_controller",
            () -> new BlockItem(SIGNAL_CONTROLLER.get(), new Item.Properties()));
    public static final DeferredItem<ItemPosSettingTool> POS_SETTING_TOOL_0 =
            ITEMS.register("pos_setting_tool_0", () -> new ItemPosSettingTool(0));
    public static final DeferredItem<ItemPosSettingTool> POS_SETTING_TOOL_1 =
            ITEMS.register("pos_setting_tool_1", () -> new ItemPosSettingTool(1));

    static {
        TABS.register("signalcontroller", () -> CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.literal("SignalControllerMod"))
                .icon(() -> SIGNAL_CONTROLLER_ITEM.get().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    output.accept(SIGNAL_CONTROLLER_ITEM.get());
                    output.accept(POS_SETTING_TOOL_0.get());
                    output.accept(POS_SETTING_TOOL_1.get());
                })
                .build());

        // 内蔵版で作られたワールドのブロック・アイテムをそのまま引き継ぐ。
        for (DeferredRegister<?> register : java.util.List.of(BLOCKS, ITEMS, BLOCK_ENTITIES)) {
            keepFormerId(register, "signal_controller");
        }
        keepFormerId(ITEMS, "pos_setting_tool_0");
        keepFormerId(ITEMS, "pos_setting_tool_1");
    }

    private static void keepFormerId(DeferredRegister<?> register, String path) {
        register.addAlias(ResourceLocation.fromNamespaceAndPath(FORMER_NAMESPACE, path),
                ResourceLocation.fromNamespaceAndPath(MODID, path));
    }

    public SignalControllerMod(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        TABS.register(modEventBus);
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event ->
                event.registrar("1").playToServer(SignalControllerPayload.TYPE,
                        SignalControllerPayload.STREAM_CODEC, SignalControllerPayload::handleOnServer));
    }
}
