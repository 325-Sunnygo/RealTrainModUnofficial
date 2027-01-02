package net.neoforged.neoforge.common.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 試験用。同じ名前なら同じプレイヤー */
public final class FakePlayerFactory {
    private static final GameProfile MINECRAFT = new GameProfile(UUID.fromString("41C82C87-7AfB-4024-BA57-13D2C99CAE77"), "[Minecraft]");
    private static final Map<Map.Entry<ServerLevel, GameProfile>, FakePlayer> PLAYERS = new HashMap<>();

    private FakePlayerFactory() {
    }

    public static FakePlayer getMinecraft(ServerLevel level) {
        return get(level, MINECRAFT);
    }

    public static FakePlayer get(ServerLevel level, GameProfile profile) {
        return PLAYERS.computeIfAbsent(Map.entry(level, profile), key -> new FakePlayer(level, profile));
    }
}
