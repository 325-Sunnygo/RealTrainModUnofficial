package jp.apple.appleextended.client;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import com.portofino.realtrainmodunofficial.item.TrainItem;
import jp.apple.appleextended.FormationCar;
import jp.apple.appleextended.TrainPlacerBlockEntity;
import jp.apple.appleextended.TrainPlacerPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import com.portofino.realtrainmodunofficial.client.screen.RtmScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** 編成エディタ。左クリックで車両選択、右クリックで向きの反転。 */
final class TrainPlacerScreen extends RtmScreen {
    private static final int COLUMNS = 5;
    private static final int SLOT_W = 50;
    private static final int SLOT_H = 20;
    private static final int MARGIN = 4;
    private static final int PANEL_W = 30 + COLUMNS * (SLOT_W + MARGIN) - MARGIN;
    private static final int PANEL_H = 65 + 4 * (SLOT_H + MARGIN) - MARGIN;
    private static final String DEFAULT_NAME = "車両";

    private final TrainPlacerBlockEntity placer;
    private final List<FormationCar> cars;
    private final List<Button> slots = new ArrayList<>();
    private String name = DEFAULT_NAME;

    TrainPlacerScreen(TrainPlacerBlockEntity placer) {
        super(Component.literal("編成エディタ"));
        this.placer = placer;
        this.cars = new ArrayList<>(placer.getCars());
    }

    private int left() {
        return (this.width - PANEL_W) / 2;
    }

    private int top() {
        return (this.height - PANEL_H) / 2;
    }

    @Override
    protected void init() {
        this.slots.clear();
        for (int i = 0; i < this.cars.size(); i++) {
            int index = i;
            FormationCar car = this.cars.get(i);
            String model = car.model().isEmpty() ? "未選択" : car.model();
            String label = (i + 1) + ":" + (car.reversed() ? "◀" : "▶") + (model.length() <= 6 ? model : model.substring(0, 6) + "…");
            this.slots.add(this.slot(i, label, () -> this.selectModel(index)));
        }
        if (this.cars.size() < FormationCar.MAX_CARS) {
            this.slot(this.cars.size(), "+", () -> {
                this.cars.add(FormationCar.EMPTY);
                this.save(false);
                this.rebuildWidgets();
            });
        }
        int y = this.top() + PANEL_H - 30;
        EditBox nameField = new EditBox(this.font, this.left() + 15, y, 160, 20, Component.literal("Name"));
        nameField.setMaxLength(TrainPlacerPayload.MAX_NAME);
        nameField.setValue(this.name);
        nameField.setResponder(value -> this.name = value);
        this.addRenderableWidget(nameField);
        this.addRenderableWidget(Button.builder(Component.literal("出力"), b -> {
            this.save(true);
            this.onClose();
        }).bounds(this.left() + 180, y, PANEL_W - 195, 20).build());
    }

    private Button slot(int index, String label, Runnable action) {
        return this.addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(
            this.left() + 15 + index % COLUMNS * (SLOT_W + MARGIN),
            this.top() + 25 + index / COLUMNS * (SLOT_H + MARGIN), SLOT_W, SLOT_H).build());
    }

    private void selectModel(int index) {
        FormationCar car = this.cars.get(index);
        this.minecraft.setScreen(AppleClient.trainSelect(
            definition -> TrainItem.accepts(TrainItem.Category.ELECTRIC, definition)
                || TrainItem.accepts(TrainItem.Category.DIESEL, definition),
            car.model(),
            model -> {
                this.cars.set(index, new FormationCar(model, car.reversed()));
                this.save(false);
            },
            () -> this));
    }

    private void save(boolean export) {
        String exportName = this.name.isBlank() ? DEFAULT_NAME : this.name.trim();
        PacketDistributor.sendToServer(new TrainPlacerPayload(this.placer.getBlockPos(), List.copyOf(this.cars), exportName, export));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1) {
            for (int i = 0; i < this.slots.size(); i++) {
                if (this.slots.get(i).isMouseOver(mouseX, mouseY)) {
                    FormationCar car = this.cars.get(i);
                    this.cars.set(i, new FormationCar(car.model(), !car.reversed()));
                    this.slots.get(i).playDownSound(this.minecraft.getSoundManager());
                    this.save(false);
                    this.rebuildWidgets();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(this.left(), this.top(), this.left() + PANEL_W, this.top() + PANEL_H, 0xCC000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        PlainText.draw(graphics, this.font, this.title, this.left() + 10, this.top() + 8, 0xFFFFFF);
        PlainText.draw(graphics, this.font, this.cars.size() + " / " + FormationCar.MAX_CARS + " 両",
            this.left() + PANEL_W - 60, this.top() + 8, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
