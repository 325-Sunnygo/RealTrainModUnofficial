package jp.apple.appleextended.client;

import com.portofino.realtrainmodunofficial.client.screen.widget.PlainText;
import jp.apple.appleextended.SounderBlockEntity;
import jp.apple.appleextended.SounderPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import com.portofino.realtrainmodunofficial.client.screen.RtmScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** サウンダーの設定 */
final class SounderScreen extends RtmScreen {
    private final SounderBlockEntity sounder;
    private String sound;
    private String soundOff;
    private boolean loop;
    private boolean redstoneSwitch;

    SounderScreen(SounderBlockEntity sounder) {
        super(Component.literal("Sounder Configuration"));
        this.sounder = sounder;
        this.sound = sounder.getSound();
        this.soundOff = sounder.getSoundOff();
        this.loop = sounder.isLoop();
        this.redstoneSwitch = sounder.isRedstoneSwitch();
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 120;
        int y = this.height / 2 - 50;
        this.button("RSIF Mode: " + onOff(this.redstoneSwitch), x, y, 240, () -> {
            this.redstoneSwitch = !this.redstoneSwitch;
            this.send();
            this.rebuildWidgets();
        });
        this.button("Select A", x, y + 25, 80, () -> this.select(name -> this.sound = name));
        this.button("Test", x + 85, y + 25, 40, () -> this.test(this.sound));
        if (this.redstoneSwitch) {
            this.button("Select B", x, y + 50, 80, () -> this.select(name -> this.soundOff = name));
            this.button("Test", x + 85, y + 50, 40, () -> this.test(this.soundOff));
        }
        this.button("Loop: " + onOff(this.loop), x, y + 75, 240, () -> {
            this.loop = !this.loop;
            this.send();
            this.rebuildWidgets();
        });
        this.button("Close", x, y + 105, 240, this::onClose);
    }

    private static String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }

    private void button(String text, int x, int y, int width, Runnable action) {
        this.addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, width, 20).build());
    }

    private void select(java.util.function.Consumer<String> setter) {
        this.minecraft.setScreen(new SoundSelectScreen(this, name -> {
            setter.accept(name);
            this.send();
        }));
    }

    private void test(String name) {
        jp.ngt.rtm.RTMCore.proxy.playSound(this.minecraft.player, name, 1.0F, 1.0F);
    }

    private void send() {
        PacketDistributor.sendToServer(new SounderPayload(this.sounder.getBlockPos(), this.sound, this.soundOff,
            this.loop, this.redstoneSwitch));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = this.width / 2 - 120;
        int y = this.height / 2 - 50;
        PlainText.centered(graphics, this.font, this.title, this.width / 2, y - 20, 0xFFFFFF);
        PlainText.draw(graphics, this.font, fileName(this.sound), x + 130, y + 31, 0xFFFFFF);
        if (this.redstoneSwitch) {
            PlainText.draw(graphics, this.font, fileName(this.soundOff), x + 130, y + 56, 0xFFFFFF);
        }
    }

    private static String fileName(String path) {
        return path.substring(path.lastIndexOf('/') + 1);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
