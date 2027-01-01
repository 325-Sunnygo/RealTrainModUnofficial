package jp.ngt.rtm.gui;

import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.ngtlib.gui.GuiScreenCustom;
import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.renderer.model.EncryptedModel;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.player.Player;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** モデルを NPM にまとめる画面 (1.12.2) */
public class GuiConvertModel extends GuiScreenCustom {
    private static final int DONE = 0, CANCEL = 1, LOAD_MODEL = 100, LOAD_JSON = 101;

    private final Player player;
    private GuiButton buttonDone;
    private File modelFile;
    private final List<File> jsonList = new ArrayList<>();

    public GuiConvertModel(Object player) {
        this.player = PlayerCompat.unwrap(player);
    }

    @Override
    public void func_73866_w_() {
        super.func_73866_w_();
        int center = this.width / 2;
        this.buttonDone = new GuiButton(DONE, center - 155, this.height - 28, 150, 20, I18n.get("gui.done"));
        this.buttonDone.field_146124_l = this.modelFile != null;
        this.field_146292_n.add(this.buttonDone);
        this.field_146292_n.add(new GuiButton(CANCEL, center + 5, this.height - 28, 150, 20, I18n.get("gui.cancel")));
        this.field_146292_n.add(new GuiButton(LOAD_MODEL, 20, 40, 100, 20, "Load Model"));
        this.field_146292_n.add(new GuiButton(LOAD_JSON, 20, 70, 100, 20, "Load JSON"));
    }

    @Override
    public void func_146284_a(GuiButton button) {
        switch (button.field_146127_k) {
            case DONE -> {
                this.exportFile();
                this.minecraft.setScreen(null);
            }
            case CANCEL -> this.minecraft.setScreen(null);
            case LOAD_MODEL -> {
                File file = NGTFileLoader.selectFile(FileType.OBJ, FileType.MQO);
                if (file != null) {
                    this.buttonDone.field_146124_l = true;
                    this.modelFile = file;
                }
            }
            case LOAD_JSON -> {
                File file = NGTFileLoader.selectFile(FileType.JSON);
                if (file != null) {
                    this.jsonList.add(file);
                }
            }
            default -> {
            }
        }
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        this.func_146276_q_();
        super.func_73863_a(mouseX, mouseY, partialTicks);
        if (this.modelFile != null) {
            this.func_73731_b(null, this.modelFile.getAbsolutePath(), 140, 45, 0xFFFFFF);
        }
        for (int i = 0; i < this.jsonList.size(); i++) {
            this.func_73731_b(null, this.jsonList.get(i).getAbsolutePath(), 140, 75 + i * 20, 0xFFFFFF);
        }
    }

    private void exportFile() {
        String name = this.modelFile.getName();
        File file = new File(NGTFileLoader.getModsDir().get(0), name.substring(0, name.lastIndexOf('.')) + "." + FileType.NPM.getExtension());
        try {
            new EncryptedModel(this.modelFile, this.jsonList.toArray(File[]::new)).exportData(file);
            NGTLog.sendChatMessage(this.player, "Export to : " + file.getAbsolutePath());
        } catch (IOException | RuntimeException e) {
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn("[RTMU] model export failed", e);
            NGTLog.sendChatMessage(this.player, "Failed to export file.");
        }
    }
}
