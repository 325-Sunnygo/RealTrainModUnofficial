package jp.apple.appleextended.client;

import com.portofino.realtrainmodunofficial.client.screen.ModelSelectScreen;
import jp.ngt.rtm.RTMConfig;
import jp.ngt.rtm.sound.MovingSoundEntity;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.apple.appleextended.AppleExtended;
import jp.apple.appleextended.SounderBlockEntity;
import jp.apple.appleextended.TrainModelBlockEntity;
import jp.apple.appleextended.TrainModelPayload;
import jp.apple.appleextended.TrainPlacerBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** 画面側の登録と車両の音 */
public final class AppleClient {
    /** 車両 → 付いている音 */
    private static final Map<Entity, MovingSoundEntity> ATTACHED = new WeakHashMap<>();

    private AppleClient() {
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AppleExtended.TRAIN_MODEL_ENTITY.get(), TrainModelRenderer::new);
    }

    public static void openScreen(BlockEntity block) {
        Screen screen = switch (block) {
            case SounderBlockEntity sounder -> new SounderScreen(sounder);
            case TrainPlacerBlockEntity placer -> new TrainPlacerScreen(placer);
            case TrainModelBlockEntity model -> new TrainModelOffsetScreen(model);
            case null, default -> null;
        };
        if (screen != null) {
            Minecraft.getInstance().setScreen(screen);
        }
    }

    public static void openTrainModelSelect(BlockEntity target) {
        if (target instanceof TrainModelBlockEntity block) {
            Minecraft.getInstance().setScreen(trainSelect(definition -> !definition.isCarType(), block.getModel(),
                model -> PacketDistributor.sendToServer(new TrainModelPayload(block.getBlockPos(), model, block.getPlacement())),
                () -> null));
        }
    }

    static Screen trainSelect(Predicate<VehicleDefinition> filter, String current, Consumer<String> onSelect, Supplier<Screen> back) {
        List<ModelSelectScreen.ModelInfo> models = VehicleRegistry.getAll().stream().filter(filter)
            .map(ModelSelectScreen.ModelInfo::of).toList();
        return new ModelSelectScreen(Component.translatable("screen.realtrainmodunofficial.select_train"), models,
            selection -> onSelect.accept(selection.modelId()), current, "").withReturnScreen(back);
    }

    /** サウンダーからの指示 */
    public static void playAttached(Entity train, String sound, boolean loop) {
        if (train == null) {
            return;
        }
        MovingSoundEntity previous = ATTACHED.remove(train);
        if (previous != null) {
            previous.stop();
        }
        if (sound.isEmpty() || sound.equals("none")) {
            return;
        }
        MovingSoundEntity playing = new MovingSoundEntity(train, sound, loop, RTMConfig.trainRunningSoundRange);
        playing.setVolume(1.0F);
        playing.setPitch(1.0F);
        ATTACHED.put(train, playing);
        Minecraft.getInstance().getSoundManager().play(playing);
    }
}
