package jp.ngt.mccompat;

import com.mojang.serialization.Dynamic;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents;
import com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge;
import com.portofino.realtrainmodunofficial.item.CarItem;
import com.portofino.realtrainmodunofficial.item.RtmWrenchItem;
import com.portofino.realtrainmodunofficial.item.TicketItem;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.ngt.rtm.block.BlockInstalled;
import jp.ngt.rtm.item.ItemAmmunition;
import jp.ngt.rtm.item.ItemCargo;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.ItemIdFix;
import net.minecraft.util.datafix.fixes.ItemStackTheFlatteningFix;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** 旧アイテム (名前 + ダメージ値) と今のアイテムの対応 */
public final class LegacyItemForms {
    private static final String RTMU = "realtrainmodunofficial";
    private static final int MOD_OFFSET = 4096, WILDCARD = 32767;
    /** 1.7.10 のデータ */
    private static final int LEGACY_VERSION = 99;
    /** 本家の名前=先頭が代表 */
    private static final String[] FAMILIES = {
        "itemRailroadSign=0:railroad_sign", "itemSignal=0:signal",
        "installedObject=3:insulator 0:fluorescent 1:plant 4:pipe 5:crossing_gate 6:railroad_sign 7:signal 8:connector_input 9:connector_output 10:atc "
            + "11:train_detector 12:ticket_gate 13:bumping_post 14:overhead_line_pole 16:point_machine 17:signboard 18:ticket_vendor 19:light 20:flag "
            + "21:stair 22:scaffold 23:speaker 24:transponder 25:mechanism",
        "itemTrain=1:train 0:diesel_train 2:freight_train 3:tanker_train 127:test_train",
        "itemMotorman=0:motorman 1:npc",
        "money=0:money_0 1:money_1 2:money_2 3:money_3 4:money_4 5:money_5 6:money_6 7:money_7 8:money_8",
        "material=0:material_shaft 1:material_wheel 2:material_engine 3:material_motor 4:material_powder 8:material_sheet_steel",
        "itemMirror=0:mirror 21:mirror_cube 23:mirror_cube 25:mirror_cube 27:mirror_cube 29:mirror_cube 31:mirror_cube 33:mirror_cube 35:mirror_cube",
        "signal_converter=0:signal_converter 1:signal_converter_rs 2:signal_converter_increment 3:signal_converter_decrement 4:signal_converter_wireless",
        "trainWorkBench=0:train_workbench 1:rail_workbench"};
    /** 名前だけが違う物 */
    private static final String[] RENAMED = ("bogie crowbar itemCargo=item_cargo ticket ticketBook=ticket_book icCard=ic_card itemLargeRail=rail wrench itemVehicle=car "
        + "itemWire=wire handgun rifle autoloading_rifle sniper_rifle smg amr razer_gun magazine_handgun magazine_rifle magazine_alr magazine_sr magazine_smg magazine_amr bullet "
        + "nvd bucketLiquid=bucket_liquid ironHacksaw=iron_hacksaw ingotSteel=ingot_steel paddle coke bellows paint_tool camera item_miniature=miniature painter "
        + "item_decoration protection_key itemLinePole=overhead_line_pole itemPipe=pipe").split(" ");
    private static final Map<String, String> VANILLA_RENAMES = Map.of("sign", "oak_sign", "cactus_green", "green_dye", "rose_red", "red_dye",
        "dandelion_yellow", "yellow_dye", "grass", "short_grass", "grass_path", "dirt_path", "zombie_pigman_spawn_egg", "zombified_piglin_spawn_egg");

    private record Form(Item family, int damage) {
    }

    private static final Map<Item, Form> FORMS = new IdentityHashMap<>();
    private static final Map<Item, Map<Integer, Item>> MEMBERS = new IdentityHashMap<>();
    private static final Map<String, Item> BY_NAME = new HashMap<>();
    private static final Map<Item, String> NAMES = new IdentityHashMap<>();
    private static final Map<Item, Integer> IDS = new IdentityHashMap<>();
    private static final Map<Integer, Item> BY_ID = new HashMap<>();

    static {
        for (String line : FAMILIES) {
            int split = line.indexOf('=');
            Item family = null;
            for (String entry : line.substring(split + 1).split(" ")) {
                int colon = entry.indexOf(':');
                Item item = own(entry.substring(colon + 1));
                if (item == null) continue;
                if (family == null) family = item;
                join(family, Integer.parseInt(entry.substring(0, colon)), item);
            }
            name("RTM", line.substring(0, split), family);
        }
        for (String entry : RENAMED) {
            int split = entry.indexOf('=');
            String legacy = split < 0 ? entry : entry.substring(0, split);
            name(legacy.equals("item_miniature") || legacy.equals("painter") ? "mcte" : legacy.equals("protection_key") ? "NGTLib" : "RTM",
                legacy, own(split < 0 ? entry : entry.substring(split + 1)));
        }
        for (int id = 1; id < 2268; id++) {
            String name = id < 256 ? LegacyBlockNames.vanilla(id) : ItemIdFix.getItem(id);
            if (name != null && !"minecraft:air".equals(name)) vanilla(id, name);
        }
    }

    private LegacyItemForms() {
    }

    private static Item own(String path) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath(RTMU, path)).orElse(null);
    }

    private static String key(String name) {
        int colon = name.indexOf(':');
        String mod = colon < 0 ? "minecraft" : name.substring(0, colon).toLowerCase(Locale.ROOT);
        String path = name.substring(colon + 1).toLowerCase(Locale.ROOT);
        return mod.equals("minecraft") ? mod + ":" + path : path.replace("_", "");
    }

    private static void name(String mod, String legacy, Item item) {
        if (item == null) return;
        BY_NAME.putIfAbsent(key(mod + ":" + legacy), item);
        NAMES.putIfAbsent(item, mod + ":" + legacy);
    }

    private static void join(Item family, int damage, Item item) {
        MEMBERS.computeIfAbsent(family, key -> new LinkedHashMap<>()).putIfAbsent(damage, item);
        FORMS.putIfAbsent(item, new Form(family, damage));
    }

    private static void vanilla(int id, String name) {
        Item family = flat(name, 0);
        if (family == null) return;
        BY_NAME.putIfAbsent(name, family);
        BY_ID.put(id, family);
        for (int damage = 0; damage < 16; damage++) {
            Item item = flat(name, damage);
            if (item == null || damage > 0 && item == family) continue;
            if (damage > 0 || flat(name, 1) != family) join(family, damage, item);
            NAMES.putIfAbsent(item, name);
            // 扉や看板はブロックよりアイテムの番号
            if (id < 256) IDS.putIfAbsent(item, id);
            else IDS.put(item, id);
        }
    }

    private static Item flat(String name, int damage) {
        String flat = ItemStackTheFlatteningFix.updateItem(name, damage);
        String path = (flat == null ? name : flat).replace("minecraft:", "");
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(VANILLA_RENAMES.getOrDefault(path, path)))
            .filter(item -> item != Items.AIR).orElse(null);
    }

    // ---- 名前と番号 ----

    /** 無ければ null */
    public static Item item(String name) {
        Item item = BY_NAME.get(key(name));
        if (item != null) return item;
        Block block = LegacyBlockNames.block(name);
        if (block != null && (item = ofBlock(block)) != Items.AIR) return item;
        ResourceLocation id = ResourceLocation.tryParse(name.toLowerCase(Locale.ROOT));
        return id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
    }

    /** 本家での名前 */
    public static String name(Item item) {
        String name = NAMES.get(family(item));
        if (name == null) name = NAMES.get(item);
        if (name != null) return name;
        return item instanceof BlockItem block ? LegacyBlockNames.name(block.getBlock()) : BuiltInRegistries.ITEM.getKey(item).toString();
    }

    public static Item item(int id) {
        if (id >= MOD_OFFSET * 2) return BuiltInRegistries.ITEM.byId(id - MOD_OFFSET * 2);
        if (id >= MOD_OFFSET) return ofBlock(LegacyBlockIds.block(id));
        Item item = BY_ID.get(id);
        return item == null ? Items.AIR : item;
    }

    public static int id(Item item) {
        Integer id = IDS.get(family(item));
        if (id != null) return id;
        return item instanceof BlockItem block ? LegacyBlockIds.id(block.getBlock()) : MOD_OFFSET * 2 + BuiltInRegistries.ITEM.getId(family(item));
    }

    /** ブロックのアイテム */
    public static Item ofBlock(Block block) {
        if (block instanceof BlockInstalled installed) {
            return item("RTM:installedObject") == null ? Items.AIR
                : com.portofino.realtrainmodunofficial.item.InstalledObjectItem.of(installed.category(0));
        }
        if (block instanceof jp.ngt.rtm.block.BlockMechanism) {
            return com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.MECHANISM_ITEM.get();
        }
        return family(block.asItem());
    }

    /** アイテムが置くブロック */
    public static Block block(Item item) {
        BlockInstalled view = item instanceof com.portofino.realtrainmodunofficial.item.InstalledObjectItem object ? BlockInstalled.of(object.getCategory()) : null;
        return view != null ? view : item == com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.MECHANISM_ITEM.get()
            ? com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.MECHANISM.get() : Block.byItem(item);
    }

    // ---- ダメージ値 ----

    /** 本家で 1 つだったアイテムの代表 */
    public static Item family(Item item) {
        Form form = FORMS.get(item);
        return form == null ? item : form.family;
    }

    public static boolean hasSubtypes(Item item) {
        return FORMS.containsKey(item) || variants(item);
    }

    private static boolean variants(Item item) {
        return item instanceof ItemCargo || item instanceof ItemAmmunition || item instanceof TicketItem || item instanceof CarItem;
    }

    /** 種類ごとの ItemStack */
    public static java.util.List<ItemStack> subItems(Item item) {
        java.util.List<ItemStack> list = new java.util.ArrayList<>();
        Map<Integer, Item> members = MEMBERS.get(family(item));
        if (members != null) members.keySet().stream().sorted().forEach(damage -> list.add(stack(family(item), 1, damage)));
        else if (item instanceof ItemAmmunition) ItemAmmunition.forEachSubItem(list::add, item);
        else if (item instanceof ItemCargo || item instanceof CarItem) for (int i = 0; i < (item instanceof CarItem ? CarItem.DEFAULT_MODELS.length : 3); i++) list.add(stack(item, 1, i));
        else list.add(item.getDefaultInstance());
        return list;
    }

    public static int damage(ItemStack stack) {
        Item item = stack.getItem();
        if (stack.isDamageableItem()) return stack.getDamageValue();
        if (item instanceof TicketItem ticket) return ticket.getRides(stack);
        if (item instanceof RtmWrenchItem) return RtmWrenchItem.getMode(stack);
        if (item instanceof CarItem) {
            return CarItem.kindOf(VehicleRegistry.getById(LegacyItemStackBridge.getSelectedModelId(stack)));
        }
        if (variants(item)) return ItemCargo.getVariant(stack);
        Form form = FORMS.get(item);
        return form == null ? stack.getDamageValue() : form.damage;
    }

    /** 本家の既定のモデル */
    public static String carModel(int damage) {
        String name = CarItem.DEFAULT_MODELS[Math.clamp(damage, 0, CarItem.DEFAULT_MODELS.length - 1)];
        return VehicleRegistry.getAll().stream().filter(def -> def.getVehicleConfig() != null && name.equals(def.getVehicleConfig().getName()))
            .map(com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition::getId).findFirst().orElse(name);
    }

    /** ItemStack の種類は変えられないので、同じ中身で作り直す */
    public static ItemStack withDamage(ItemStack stack, int damage) {
        Map<Integer, Item> members = MEMBERS.get(family(stack.getItem()));
        Item item = members == null ? stack.getItem() : members.getOrDefault(damage, family(stack.getItem()));
        ItemStack result = item == stack.getItem() ? stack : stack.transmuteCopy(item, stack.getCount());
        if (result.isDamageableItem()) {
            result.setDamageValue(damage);
        } else if (item instanceof TicketItem ticket) {
            ticket.setRides(result, damage);
        } else if (item instanceof RtmWrenchItem) {
            RtmWrenchItem.setMode(result, damage);
        } else if (item instanceof CarItem) {
            if (damage != damage(result)) LegacyItemStackBridge.setSelectedModelData(result, carModel(damage), "");
        } else if (variants(item)) {
            result.set(RealTrainModUnofficialComponents.ITEM_VARIANT.get(), damage);
        }
        return result;
    }

    public static ItemStack stack(Item item, int count, int damage) {
        Form form = FORMS.get(item);
        if (form != null && form.family != item && form.damage != damage) {
            // 本家で別アイテムだった物 (架線柱・パイプ)
            ItemStack legacy = new ItemStack(item, count);
            if (item instanceof jp.ngt.rtm.item.ItemWithModel model && form.damage == 14 && damage > 0 && damage < 4) {
                model.setModelName(legacy, new String[]{"LinePoleFrame01", "LinePole02", "SignalPole01"}[damage - 1]);
            }
            return legacy;
        }
        ItemStack stack = new ItemStack(family(item), count);
        return stack.isEmpty() || damage == WILDCARD ? stack : withDamage(stack, damage);
    }

    // ---- NBT ----

    /** writeToNBT */
    public static CompoundTag save(ItemStack stack, CompoundTag tag) {
        tag.putString("id", name(stack.getItem()));
        tag.putByte("Count", (byte) stack.getCount());
        tag.putShort("Damage", (short) damage(stack));
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null) tag.put("tag", data.copyTag());
        var registries = registries();
        if (registries != null) tag.put("RTMU", stack.save(registries));
        return tag;
    }

    /** 本家の形式と save の形式。無ければ EMPTY */
    public static ItemStack load(CompoundTag tag) {
        int count = tag.getByte("Count"), damage = tag.getShort("Damage");
        var registries = registries();
        if (tag.contains("RTMU", Tag.TAG_COMPOUND) && registries != null) {
            ItemStack stack = ItemStack.parseOptional(registries, tag.getCompound("RTMU"));
            stack.setCount(count);
            return custom(damage == damage(stack) ? stack : withDamage(stack, damage), tag);
        }
        boolean named = tag.contains("id", Tag.TAG_STRING);
        Item item = named ? item(tag.getString("id")) : item(tag.getShort("id"));
        if (item == null || item == Items.AIR || count <= 0) return ItemStack.EMPTY;
        if (registries != null && BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("minecraft") && !tag.getCompound("tag").isEmpty()) {
            CompoundTag old = tag.copy();
            if (named && IDS.containsKey(item)) old.putShort("id", IDS.get(item).shortValue());
            Dynamic<Tag> fixed = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, old),
                LEGACY_VERSION, SharedConstants.getCurrentVersion().getDataVersion().getVersion());
            if (fixed.getValue() instanceof CompoundTag value) {
                ItemStack stack = ItemStack.parseOptional(registries, value);
                if (!stack.isEmpty()) return stack;
            }
        }
        return custom(stack(item, count, damage), tag);
    }

    private static ItemStack custom(ItemStack stack, CompoundTag tag) {
        if (!stack.isEmpty() && tag.contains("tag", Tag.TAG_COMPOUND)) stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag.getCompound("tag")));
        return stack;
    }

    public static net.minecraft.core.HolderLookup.Provider registries() {
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server != null) return server.registryAccess();
        return net.neoforged.fml.loading.FMLEnvironment.dist.isClient() ? Client.registries() : null;
    }

    private static final class Client {
        static net.minecraft.core.HolderLookup.Provider registries() {
            var connection = net.minecraft.client.Minecraft.getInstance().getConnection();
            return connection == null ? null : connection.registryAccess();
        }
    }
}
