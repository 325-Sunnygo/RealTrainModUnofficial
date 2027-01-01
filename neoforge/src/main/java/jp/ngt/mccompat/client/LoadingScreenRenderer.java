package jp.ngt.mccompat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** LoadingScreenRenderer。画面の下に文字を出す */
public final class LoadingScreenRenderer {
    public static final LoadingScreenRenderer INSTANCE = new LoadingScreenRenderer();
    private String title = "";

    private LoadingScreenRenderer() {
    }

    private void show(String text) {
        Minecraft.getInstance().gui.setOverlayMessage(Component.literal(text), false);
    }

    /** resetProgressAndMessage */
    public void func_73721_b(String text) { this.func_73720_a(text); }

    /** displaySavingString */
    public void func_73720_a(String text) {
        this.title = text;
        this.show(text);
    }

    /** displayLoadingString */
    public void func_73719_c(String text) { this.show(this.title + " " + text); }

    public void func_73722_d(String text) { this.func_73720_a(text); }

    /** setLoadingProgress */
    public void func_73718_a(int percent) { this.show(this.title + " " + percent + "%"); }

    /** setDoneWorking */
    public void func_146586_a() { this.show(""); }
}
