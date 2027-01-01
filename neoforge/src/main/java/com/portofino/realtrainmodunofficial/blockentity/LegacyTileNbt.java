package com.portofino.realtrainmodunofficial.blockentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import jp.ngt.mccompat.LegacyBlockNames;
import jp.ngt.rtm.block.BlockInstalled;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Locale;
import java.util.Objects;

/** 設置物の NBT を本家の形式と相互に変換する。今の形式は "RTMU" に入れて持ち回る */
public final class LegacyTileNbt {
    private static final String MODERN = "RTMU";
    private static final String TILE_ID = "realtrainmodunofficial:installed_object", MECHANISM_ID = "realtrainmodunofficial:mechanism";
    /** 色をメタ値で持っていた頃の枠 */
    private static final int[] FRAME_COLORS = {
        0x191919, 0x993333, 0x667F33, 0x664C33, 0x334CB2, 0x7F3FB2, 0x4C7F99, 0x999999,
        0x4C4C4C, 0xF27FA5, 0x7FCC19, 0xE5E533, 0x6699D8, 0xB24CD8, 0xD87F33, 0xFFFFFF};

    private LegacyTileNbt() {
    }

    // ---- 名前 ----

    private static InstalledObjectCategory category(CompoundTag modern, InstalledObjectCategory fallback) {
        try {
            return InstalledObjectCategory.valueOf(modern.getString("Category"));
        } catch (IllegalArgumentException unknown) {
            return fallback;
        }
    }

    private static String bare(String id) {
        return id.substring(id.lastIndexOf(':') + 1);
    }

    private static boolean textured(InstalledObjectCategory category) {
        return category == InstalledObjectCategory.SIGNBOARD || category == InstalledObjectCategory.RAILROAD_SIGN || category == InstalledObjectCategory.FLAG;
    }

    private static String textureKey(InstalledObjectCategory category) {
        return category == InstalledObjectCategory.SIGNBOARD ? "name" : category == InstalledObjectCategory.FLAG ? "TextureName" : "textureName";
    }

    /** Yaw が向きそのものの種類。他は向きへ足す値 */
    public static boolean turnsByYaw(InstalledObjectCategory category) {
        return switch (category) {
            case CROSSING, LIGHT, POINT, TICKET_GATE, SPEAKER, TICKET_VENDOR, PLANT, RAILROAD_SIGN -> true;
            default -> false;
        };
    }

    private static String tileId(InstalledObjectCategory category, boolean framework) {
        return switch (category) {
            case INSULATOR -> "TEInsulator";
            case CONNECTOR_INPUT, CONNECTOR_OUTPUT -> "TEConnector";
            case FLUORESCENT -> "fluorescent";
            case SIGNAL -> "TESignal";
            case CROSSING -> "TECrossingGate";
            case RAILROAD_SIGN -> "TERailroadSign";
            case TICKET_GATE -> "TETurnstile";
            case POINT -> "TEPoint";
            case SIGNBOARD -> "TESignBoard";
            case TICKET_VENDOR -> "TETicketVendor";
            case LIGHT -> "TELight";
            case SPEAKER -> "TESpeaker";
            case PIPE -> "TEPipe";
            case SCAFFOLD -> "TEScaffold";
            case STAIR -> "TEScaffoldStairs";
            case FLAG -> "TEFlag";
            case PLANT -> "TEPlantOrnament";
            case MECHANISM -> "TEMechanism";
            default -> "TEPole";
        };
    }

    /** パックを問わず、種類と名前で探す */
    public static String objectId(InstalledObjectCategory category, String model) {
        InstalledObjectDefinition definition = InstalledObjectRegistry.getByBareName(model, category);
        return definition != null && definition.getCategory() == category ? definition.getId() : category.name().toLowerCase(Locale.ROOT) + ":legacy:" + model;
    }

    /** 看板・標識・旗は画像のパス */
    public static String textureId(InstalledObjectCategory category, String texture) {
        String wanted = texture.toLowerCase(Locale.ROOT), leaf = wanted.substring(wanted.lastIndexOf('/') + 1), sameLeaf = null;
        for (InstalledObjectDefinition definition : InstalledObjectRegistry.getByCategory(category)) {
            String own = definition.getButtonTexture().toLowerCase(Locale.ROOT);
            if (own.equals(wanted) || own.endsWith("/" + wanted) || wanted.endsWith("/" + own)) {
                return definition.getId();
            }
            if (sameLeaf == null && own.substring(own.lastIndexOf('/') + 1).equals(leaf)) {
                sameLeaf = definition.getId();
            }
        }
        return sameLeaf != null ? sameLeaf : objectId(category, texture.substring(texture.lastIndexOf('/') + 1).replaceFirst("\\.(png|json)$", ""));
    }

    private static String texturePath(String definitionId) {
        InstalledObjectDefinition definition = InstalledObjectRegistry.getById(definitionId);
        return definition == null ? bare(definitionId) : definition.getButtonTexture();
    }

    private static void copy(CompoundTag from, String key, CompoundTag to, String target) {
        Tag value = from.get(key);
        if (value != null) {
            to.put(target, value.copy());
        }
    }

    // ---- 今の形式 → 本家 ----

    /** modern: id と位置まで入った今の形式 */
    public static CompoundTag toLegacy(CompoundTag modern) {
        InstalledObjectCategory category = category(modern, InstalledObjectCategory.LIGHT);
        String definition = modern.getString("DefinitionId");
        CompoundTag out = new CompoundTag();
        out.putString("id", tileId(category, modern.getBoolean("Framework")));
        for (String key : new String[]{"x", "y", "z", "offsetX", "offsetY", "offsetZ"}) {
            copy(modern, key, out, key);
        }
        boolean signal = category == InstalledObjectCategory.SIGNAL;
        out.putFloat("Yaw", modern.getFloat(signal ? "SignalBodyYaw" : turnsByYaw(category) ? "Yaw" : "AdjustYaw"));
        out.putFloat("RotationRoll", modern.getFloat("AdjustRoll"));
        out.putFloat("RotationPitch", modern.getFloat("AdjustPitch"));
        out.putFloat("Scale", modern.contains("AdjustScale") ? modern.getFloat("AdjustScale") : 1.0F);

        CompoundTag state = new CompoundTag(), old = modern.getCompound("State");
        state.put("DataMap", old.getCompound("DataMap").copy());
        state.putString("Name", old.contains("CustomName") ? old.getString("CustomName") : "no_name");
        state.putInt("Color", old.contains("Color") ? old.getInt("Color") : 0xFFFFFF);
        state.putString("ResourceName", textured(category) ? texturePath(definition) : bare(definition));
        out.put("State", state);
        if (textured(category)) {
            out.putString(textureKey(category), texturePath(definition));
        } else {
            out.putString(signal ? "modelName" : "ModelName", bare(definition));
        }
        out.putBoolean("isGettingPower", modern.getBoolean("Powered"));
        if (modern.contains("Connections", Tag.TAG_LIST)) {
            ListTag list = new ListTag();
            for (Tag tag : modern.getList("Connections", Tag.TAG_COMPOUND)) {
                CompoundTag from = (CompoundTag) tag, to = new CompoundTag();
                to.putBoolean("IsRoot", from.getBoolean("Root"));
                to.putInt("x", from.getInt("X"));
                to.putInt("y", from.getInt("Y"));
                to.putInt("z", from.getInt("Z"));
                to.putInt("type", from.getByte("Type"));
                to.putString("ModelName", bare(from.getString("Wire")));
                list.add(to);
            }
            out.put("connections", list);
        }
        int face = Math.max(modern.getInt("MountFace"), 0);
        switch (category) {
            case INSULATOR, CONNECTOR_INPUT -> out.putInt("blockMeta", face);
            case CONNECTOR_OUTPUT -> out.putInt("blockMeta", face + 6);
            case FLUORESCENT -> {
                out.putByte("dir", modern.getByte("FluorescentDir"));
                out.putFloat("RandomScale", modern.getFloat("RandomScale"));
            }
            case PIPE -> out.putByte("AttachedSide", (byte) face);
            case PLANT -> out.putFloat("RandomScale", modern.getFloat("RandomScale"));
            case POINT -> {
                out.putBoolean("Activated", modern.getBoolean("PointActivated"));
                out.putFloat("Move", modern.getFloat("PointMove"));
            }
            case TICKET_GATE -> out.putInt("Count", modern.getInt("GateCount"));
            case SCAFFOLD, STAIR -> out.putByte("direction", (byte) (Math.round(modern.getFloat("Yaw") / 90.0F) & 3));
            case SIGNBOARD -> {
                out.putByte("dir", modern.getByte("SignDir"));
                copy(modern, "Texts", state, "Texts");
                copy(modern, "TimeTableSetting", state, "TimeTableSetting");
            }
            case MECHANISM -> {
                out.put("state", state.copy());
                copyMechanism(modern, out);
                CompoundTag wire = out.getCompound("wire_state");
                if (wire.contains("ResourceName")) {
                    wire.putString("ResourceName", bare(wire.getString("ResourceName")));
                }
            }
            case SIGNAL -> signalToLegacy(modern, out);
            default -> {
            }
        }
        out.put(MODERN, modern.copy());
        return out;
    }

    private static void copyMechanism(CompoundTag from, CompoundTag to) {
        for (String key : new String[]{"side", "dir", "source", "source_player", "invert", "wire_state"}) {
            copy(from, key, to, key);
        }
    }

    private static void signalToLegacy(CompoundTag modern, CompoundTag out) {
        out.putInt("blockDir", Math.round(modern.getFloat("Yaw") / 90.0F) & 3);
        out.putInt("Signal", modern.getInt("Electricity"));
        if (!modern.contains("SignalOrigBlock")) {
            return;
        }
        BlockState base = NbtUtils.readBlockState(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), modern.getCompound("SignalOrigBlock"));
        CompoundTag tile = modern.getCompound("SignalOrigTile");
        if (base.is(RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get()) && tile.contains("Category")) {
            InstalledObjectBlockEntity inner = new InstalledObjectBlockEntity(net.minecraft.core.BlockPos.ZERO, base);
            inner.loadPlain(tile);
            base = BlockInstalled.view(inner);
            tile = toLegacy(tile);
        }
        out.putString("blockName", LegacyBlockNames.name(base.getBlock()));
        out.putInt("blockMeta", jp.ngt.mccompat.init.Blocks.metaOf(base));
        if (!tile.isEmpty()) {
            out.put("BaseBlockData", tile);
        }
    }

    // ---- 本家 → 今の形式 ----

    /**
     * tag: 本家の形式か、今の形式。
     * current: 読ませる前の中身 (tag に無い値はこれが残る)。meta: 本家のメタ値
     */
    public static CompoundTag toModern(CompoundTag tag, CompoundTag current, InstalledObjectCategory category, int meta) {
        CompoundTag base, legacy = tag;
        if (tag.contains(MODERN, Tag.TAG_COMPOUND)) {
            // 書き換えられた所だけを重ねる
            base = tag.getCompound(MODERN).copy();
            CompoundTag expected = toLegacy(base);
            legacy = new CompoundTag();
            for (String key : tag.getAllKeys()) {
                if (!key.equals(MODERN) && !Objects.equals(tag.get(key), expected.get(key))) {
                    legacy.put(key, tag.get(key).copy());
                }
            }
            category = category(base, category);
        } else if (tag.contains("DefinitionId")) {
            return tag.copy();
        } else {
            base = current == null ? new CompoundTag() : current.copy();
        }
        overlay(base, legacy, category, meta);
        base.putString("id", category(base, category) == InstalledObjectCategory.MECHANISM ? MECHANISM_ID : TILE_ID);
        return base;
    }

    private static void overlay(CompoundTag base, CompoundTag tile, InstalledObjectCategory category, int meta) {
        if (category == InstalledObjectCategory.CONNECTOR_INPUT && (tile.getString("id").toLowerCase(Locale.ROOT).endsWith("connectorout") || meta >= 6)) {
            category = InstalledObjectCategory.CONNECTOR_OUTPUT;
        }
        if (category == InstalledObjectCategory.MECHANISM && tile.contains("state")) {
            tile = tile.copy();
            tile.put("State", tile.getCompound("state"));
        }
        base.putString("Category", category.name());
        CompoundTag state = tile.getCompound("State");
        boolean signal = category == InstalledObjectCategory.SIGNAL;

        String name = state.getString("ResourceName");
        for (String key : textured(category) ? new String[]{textureKey(category)} : new String[]{"ModelName", "modelName"}) {
            if (name.isEmpty()) {
                name = tile.getString(key);
            }
        }
        if (category == InstalledObjectCategory.TICKET_VENDOR && name.equals("Turnstile01")) {
            name = "Vendor01";
        }
        String known = base.getString("DefinitionId");
        if (!name.isEmpty()) {
            // 同じ名前ならパックを変えない
            if (textured(category) ? !texturePath(known).equals(name) : !bare(known).equals(name)) {
                base.putString("DefinitionId", textured(category) ? textureId(category, name) : objectId(category, name));
            }
        } else if (tile.contains("id") && !tile.contains("State")) {
            // モデル名を持たない頃のデータ
            String old = switch (category) {
                case FLUORESCENT -> meta == 2 ? "Fluorescent01Broken" : meta > 2 ? "FluorescentCovered01" : "";
                case OVERHEAD_LINE_POLE -> base.getBoolean("Framework") ? "" : meta == 1 ? "LinePoleFrame01" : meta == 2 ? "LinePole02" : meta == 3 ? "SignalPole01" : "";
                default -> "";
            };
            if (!old.isEmpty()) {
                base.putString("DefinitionId", objectId(category, old));
            }
            if (base.getBoolean("Framework") || category == InstalledObjectCategory.SCAFFOLD || category == InstalledObjectCategory.STAIR) {
                state = new CompoundTag();
                state.putInt("Color", FRAME_COLORS[meta & 15]);
            }
        }
        if (!state.isEmpty()) {
            CompoundTag modern = new CompoundTag();
            modern.put("DataMap", state.getCompound("DataMap").copy());
            modern.putInt("Color", state.contains("Color", Tag.TAG_ANY_NUMERIC) ? state.getInt("Color") : 0xFFFFFF);
            String custom = state.getString("Name");
            if (!custom.isEmpty() && !custom.equals("no_name")) {
                modern.putString("CustomName", custom);
            }
            copy(base.getCompound("State"), "ExclusionParts", modern, "ExclusionParts");
            base.put("State", modern);
            base.putInt("Color", modern.getInt("Color"));
            copy(state, "Texts", base, "Texts");
            copy(state, "TimeTableSetting", base, "TimeTableSetting");
        }

        for (String key : new String[]{"offsetX", "offsetY", "offsetZ"}) {
            copy(tile, key, base, key);
        }
        copy(tile, "Yaw", base, signal ? "SignalBodyYaw" : turnsByYaw(category) ? "Yaw" : "AdjustYaw");
        copy(tile, tile.contains("apRotZ") ? "apRotZ" : "RotationRoll", base, "AdjustRoll");
        copy(tile, tile.contains("apRotX") ? "apRotX" : "RotationPitch", base, "AdjustPitch");
        copy(tile, tile.contains("apScale") ? "apScale" : "Scale", base, "AdjustScale");
        if (tile.contains("isGettingPower")) {
            base.putBoolean("Powered", tile.getBoolean("isGettingPower"));
        }
        if (tile.contains("connections", Tag.TAG_LIST)) {
            base.put("Connections", connections(tile.getList("connections", Tag.TAG_COMPOUND)));
        }
        copy(tile, "RandomScale", base, "RandomScale");

        switch (category) {
            case CONNECTOR_INPUT, CONNECTOR_OUTPUT -> {
                for (Tag tag : base.getList("Connections", Tag.TAG_COMPOUND)) {
                    CompoundTag connection = (CompoundTag) tag;
                    if (connection.getByte("Type") == 3) {
                        base.putInt("DirectX", connection.getInt("X"));
                        base.putInt("DirectY", connection.getInt("Y"));
                        base.putInt("DirectZ", connection.getInt("Z"));
                    }
                }
            }
            case SIGNBOARD -> copy(tile, "dir", base, "SignDir");
            case FLUORESCENT -> copy(tile, "dir", base, "FluorescentDir");
            case SCAFFOLD, STAIR -> {
                if (tile.contains("direction")) {
                    base.putFloat("Yaw", tile.getByte("direction") * 90.0F);
                }
            }
            case PIPE -> {
                if (tile.contains("AttachedSide")) {
                    base.putInt("MountFace", tile.getByte("AttachedSide"));
                } else if (tile.contains("dir")) {
                    base.putInt("MountFace", switch (tile.getByte("dir")) {
                        case 0 -> 4;
                        case 2 -> 2;
                        default -> 0;
                    });
                }
            }
            case POINT -> {
                if (tile.contains("Activated")) {
                    base.putBoolean("PointActivated", tile.getBoolean("Activated"));
                }
                copy(tile, "Move", base, "PointMove");
            }
            case TICKET_GATE -> copy(tile, "Count", base, "GateCount");
            case MECHANISM -> {
                copyMechanism(tile, base);
                // 本家は高さ 0 を持ち主の印にする
                if (tile.contains("source") && !tile.contains("source_player")) {
                    int[] source = tile.getIntArray("source");
                    base.putBoolean("source_player", source.length == 3 && source[1] == 0);
                }
            }
            case SIGNAL -> signalToModern(base, tile, meta);
            default -> {
            }
        }
    }

    private static ListTag connections(ListTag legacy) {
        ListTag out = new ListTag();
        for (Tag tag : legacy) {
            CompoundTag old = (CompoundTag) tag;
            int type = old.getInt("type");
            if (type == 50 || type == 51) {
                continue;   // 手に持っている途中の電線
            }
            String wire = old.getCompound("State").getString("ResourceName");
            if (wire.isEmpty()) {
                wire = old.getString("ModelName");
            }
            if (type == 2) {
                type = 1;
                wire = wire.isEmpty() ? "SimpleCatenary" : wire;
            } else if (type == 1 && wire.isEmpty()) {
                wire = "BasicWireBlack";
            }
            CompoundTag connection = new CompoundTag();
            connection.putBoolean("Root", !old.contains("IsRoot") || old.getBoolean("IsRoot"));
            connection.putInt("X", old.getInt("x"));
            connection.putInt("Y", old.getInt("y"));
            connection.putInt("Z", old.getInt("z"));
            connection.putByte("Type", (byte) type);
            connection.putString("Wire", wire.isEmpty() ? "" : objectId(InstalledObjectCategory.WIRE, wire));
            out.add(connection);
        }
        return out;
    }

    /** 信号機は、付ける前のブロックを中に持つ */
    private static void signalToModern(CompoundTag base, CompoundTag tile, int meta) {
        if (tile.contains("blockDir")) {
            base.putFloat("Yaw", tile.getInt("blockDir") * 90.0F);
            base.putFloat("AdjustYaw", 0.0F);
        }
        copy(tile, "Signal", base, "Electricity");
        CompoundTag state = tile.getCompound("State");
        boolean inState = state.contains("BlockName");
        String name = inState ? state.getString("BlockName") : tile.getString("blockName");
        if (name.isEmpty()) {
            return;
        }
        int baseMeta = inState ? state.getByte("BlockMetadata") : tile.contains("blockMeta") ? tile.getInt("blockMeta") : meta;
        BlockState block = LegacyBlockNames.state(name, baseMeta);
        if (block == null) {
            block = jp.ngt.ngtlib.block.LegacyBlockStates.toState(name, baseMeta);
        }
        CompoundTag inner = tile.getCompound("BaseBlockData");
        if (block.getBlock() instanceof BlockInstalled installed) {
            InstalledObjectBlockEntity made = BlockInstalled.createTile(net.minecraft.core.BlockPos.ZERO, block);
            inner = toModern(inner, made.savePlain(), installed.category(baseMeta), baseMeta);
            for (String key : new String[]{"x", "y", "z"}) {
                copy(tile, key, inner, key);
            }
            block = RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get().defaultBlockState();
        }
        base.put("SignalOrigBlock", NbtUtils.writeBlockState(block));
        if (inner.isEmpty()) {
            base.remove("SignalOrigTile");
        } else {
            base.put("SignalOrigTile", inner);
        }
    }

    /** 置いてある設置物の、本家のメタ値 */
    public static int meta(InstalledObjectBlockEntity tile) {
        return Mth.clamp(jp.ngt.mccompat.init.Blocks.metaOf(BlockInstalled.view(tile)), 0, 15);
    }
}
