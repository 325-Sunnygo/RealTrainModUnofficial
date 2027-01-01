package jp.ngt.mccompat.client;

import jp.ngt.mccompat.world.Achievement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

/** GuiAchievement: 右上の知らせ */
public final class GuiAchievement {
    public static final GuiAchievement INSTANCE = new GuiAchievement();

    private GuiAchievement() {
    }

    /** displayAchievement, displayUnformattedAchievement */
    public void func_146256_a(Achievement achievement) { this.show("achievement.get", achievement.func_75989_e(), achievement); }
    public void func_146255_b(Achievement achievement) { this.show(null, achievement.func_75989_e(), achievement); }

    private void show(String title, String text, Achievement achievement) {
        Component name = achievement.func_150951_e();
        Minecraft.getInstance().getToasts().addToast(title == null
            ? SystemToast.multiline(Minecraft.getInstance(), SystemToast.SystemToastId.PERIODIC_NOTIFICATION, name, Component.literal(text))
            : new SystemToast(SystemToast.SystemToastId.PERIODIC_NOTIFICATION, Component.translatable("advancements.toast.task"), name));
    }

    /** updateAchievementWindow: 今は自分で動く */
    public void func_146254_a() {
    }

    /** clearAchievements */
    public void func_146257_b() { Minecraft.getInstance().getToasts().clear(); }
}
