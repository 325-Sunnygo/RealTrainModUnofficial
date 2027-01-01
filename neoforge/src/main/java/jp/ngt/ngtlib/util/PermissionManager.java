package jp.ngt.ngtlib.util;

import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.io.NGTText;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** 誰に何をさせるか (mods/ngt/permission.txt) */
public final class PermissionManager {
    public static final PermissionManager INSTANCE = new PermissionManager();
    private static final String ALL = "-all";
    private static final String ALL_PERMIT = "fixrtm.all_permit";
    private static final String NEGATIVE = "negative.";

    private final File saveFile = new File(new File(NGTFileLoader.getModsDir().get(0), "ngt"), "permission.txt");
    private final Map<String, Set<String>> permissionMap = new ConcurrentHashMap<>();

    private PermissionManager() {
        for (String category : new String[]{"editVehicle", "editRail", "driveTrain", "changeModel", "editOrnament",
                "useRazer", "useGun", "useCannon"}) {
            this.registerPermission(category);
        }
    }

    public void save() {
        this.saveFile.getParentFile().mkdirs();
        NGTText.writeToText(this.saveFile, this.permissionMap.entrySet().stream()
            .map(entry -> entry.getKey() + ":" + String.join(",", entry.getValue())).toArray(String[]::new));
    }

    public void load() {
        if (!this.saveFile.exists()) {
            return;
        }
        for (String line : NGTText.readText(this.saveFile, "")) {
            String[] split = line.split(":");
            if (split.length == 2) {
                this.getPlayerList(split[0]).addAll(List.of(split[1].split(",")));
            }
        }
    }

    public Collection<String> getPlayerList(String category) {
        return this.permissionMap.computeIfAbsent(category, key -> new HashSet<>());
    }

    public void registerPermission(String category) {
        this.getPlayerList(category);
        this.getPlayerList(NEGATIVE + category);
    }

    public void showPermissionList(Object sender) {
        this.permissionMap.forEach((category, names) -> send(sender, category + ": " + String.join(", ", names)));
    }

    public List<String> getPermissionList() {
        return new ArrayList<>(this.permissionMap.keySet());
    }

    public void addPermission(Object sender, String target, String category) {
        if (!this.isOp(sender)) {
            send(sender, "Only operator can use this command.");
            return;
        }
        this.getPlayerList(category).add(target);
        NGTLog.sendChatMessageToAll("Add permission (%s) to %s.", category, target);
        this.save();
    }

    public void removePermission(Object sender, String target, String category) {
        if (!this.isOp(sender)) {
            send(sender, "Only operator can use this command.");
            return;
        }
        this.getPlayerList(category).remove(target);
        NGTLog.sendChatMessageToAll("Remove permission (%s) from %s.", category, target);
        this.save();
    }

    /** 誰かに許可か禁止を付けた物だけ制限する */
    public boolean isLimited(String category) {
        return !this.getPlayerList(category).isEmpty() || !this.getPlayerList(NEGATIVE + category).isEmpty();
    }

    public boolean hasPermission(Object sender, String category) {
        boolean has = this.check(sender, category);
        if (!has) {
            send(sender, "%s need permission (%s).", name(sender), category);
        }
        return has;
    }

    private boolean check(Object sender, String category) {
        String name = name(sender);
        if (this.getPlayerList(NEGATIVE + category).contains(name)) {
            return false;
        }
        if (!category.equals(ALL_PERMIT) && this.check(sender, ALL_PERMIT) || this.isOp(sender)) {
            return true;
        }
        Collection<String> names = this.getPlayerList(category);
        return names.contains(name) || names.contains(ALL);
    }

    /** 1 人用なら誰でも */
    public boolean isOp(Object sender) {
        Object source = unwrap(sender);
        if (source instanceof CommandSourceStack stack) {
            return stack.getEntity() instanceof Player player ? this.isOp(player) : stack.hasPermission(2);
        }
        if (source instanceof Player player) {
            MinecraftServer server = player.getServer();
            return server != null && (!NGTUtil.isSMP() || server.getPlayerList().isOp(player.getGameProfile()));
        }
        return source instanceof MinecraftServer;
    }

    private static Object unwrap(Object sender) {
        Player player = jp.ngt.mccompat.PlayerCompat.unwrap(sender);
        return player == null ? sender : player;
    }

    private static String name(Object sender) {
        Object source = unwrap(sender);
        return source instanceof Player player ? player.getGameProfile().getName()
            : source instanceof CommandSourceStack stack ? stack.getTextName() : "Server";
    }

    private static void send(Object sender, String message, Object... objects) {
        Object source = unwrap(sender);
        if (source instanceof CommandSourceStack stack) {
            stack.sendSystemMessage(Component.translatable(message, objects));
        } else if (source instanceof Player player) {
            NGTLog.sendChatMessage(player, message, objects);
        }
    }

    public Set<String> getPlayerSet(String category) {
        return Set.copyOf(this.getPlayerList(category));
    }

    public boolean hasPermissionInternal(Object sender, String category) {
        return this.check(sender, category);
    }
}
