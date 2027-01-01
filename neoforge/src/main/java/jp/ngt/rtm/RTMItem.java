package jp.ngt.rtm;

import net.minecraft.world.item.Item;

/** 本家のアイテム名 */
@SuppressWarnings("unused")
public final class RTMItem {
    /** レールアイテムの描画の種類 */
    public static final byte RAIL_ICON = 6;
    public static final byte RAIL_SHAPE = 8;

    private RTMItem() {
    }

    public static Item itemLargeRail;
    public static Item itemWire;
    public static Item installedObject;
    public static Item crowbar;

    public static Item itemtrain;
    public static Item itemVehicle;
    public static Item itemSignal;
    public static Item itemRailroadSign;
    public static Item itemLinePole;
    public static Item itemPipe;
    public static Item icCard;
    public static Item wrench;
    public static Item ticket;
    public static Item signboard;
    public static Item speaker;
    public static Item turnstile;
    public static Item fluorescent;
    public static Item light;
    public static Item crossingGate;
    public static Item point;
    public static Item connector;
    public static Item bumpingPost;
    public static Item miniature;

    public static Item handgun;
    public static Item rifle;
    public static Item autoloading_rifle;
    public static Item sniper_rifle;
    public static Item smg;
    public static Item amr;
    public static Item razer_gun;
    public static Item magazine_handgun;
    public static Item magazine_rifle;
    public static Item magazine_alr;
    public static Item magazine_sr;
    public static Item magazine_smg;
    public static Item magazine_amr;
    public static Item bullet;
    public static Item nvd;
    public static Item iron_hacksaw;
    public static Item paddle;
    public static Item coke;
    public static Item bellows;
    public static Item camera;
    public static Item bogie;
    public static Item mirror;
    public static Item ticketBook;
    public static Item material;
    public static Item itemMotorman;
    public static Item itemCargo;
    public static Item bucketLiquid;
    public static Item money;
    public static Item steel_ingot;
    public static Item paintTool;
    public static Item decoration_block;

    static {
        try {
            itemLargeRail = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.RAIL_ITEM.get();
            itemWire = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.WIRE_ITEM.get();
            installedObject = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.INSULATOR_ITEM.get();
            crowbar = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.CROWBAR_ITEM.get();

            itemtrain = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.TRAIN_ITEM.get();
            itemVehicle = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.CAR_ITEM.get();
            itemSignal = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.SIGNAL_ITEM.get();
            itemRailroadSign = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.RAILROAD_SIGN_ITEM.get();
            itemLinePole = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.OVERHEAD_LINE_POLE_ITEM.get();
            itemPipe = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.PIPE_ITEM.get();
            icCard = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.IC_CARD_ITEM.get();
            wrench = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.WRENCH_ITEM.get();
            ticket = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.TICKET_ITEM.get();
            handgun = find("handgun");
            rifle = find("rifle");
            autoloading_rifle = find("autoloading_rifle");
            sniper_rifle = find("sniper_rifle");
            smg = find("smg");
            amr = find("amr");
            razer_gun = find("razer_gun");
            magazine_handgun = find("magazine_handgun");
            magazine_rifle = find("magazine_rifle");
            magazine_alr = find("magazine_alr");
            magazine_sr = find("magazine_sr");
            magazine_smg = find("magazine_smg");
            magazine_amr = find("magazine_amr");
            bullet = find("bullet");
            nvd = find("nvd");
            iron_hacksaw = find("iron_hacksaw");
            paddle = find("paddle");
            coke = find("coke");
            bellows = find("bellows");
            camera = find("camera");
            bogie = find("bogie");
            mirror = find("mirror");
            ticketBook = find("ticket_book");
            material = find("material_shaft");
            itemMotorman = find("motorman");
            itemCargo = find("item_cargo");
            bucketLiquid = find("bucket_liquid");
            money = find("money_0");
            steel_ingot = find("ingot_steel");
            paintTool = find("paint_tool");
            decoration_block = find("item_decoration");
            signboard = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.SIGNBOARD_ITEM.get();
            speaker = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.SPEAKER_ITEM.get();
            turnstile = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.TICKET_GATE_ITEM.get();
            fluorescent = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.FLUORESCENT_ITEM.get();
            light = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.LIGHT_ITEM.get();
            crossingGate = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.CROSSING_GATE_ITEM.get();
            point = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.POINT_MACHINE_ITEM.get();
            connector = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.CONNECTOR_INPUT_ITEM.get();
            bumpingPost = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.BUMPING_POST_ITEM.get();
            miniature = com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.MINIATURE_ITEM.get();
        } catch (Throwable t) {
            jp.ngt.ngtlib.io.NGTLog.debug("[RTMItem] item statics not ready: " + t);
        }
    }

    /** 鏡のアイテムの番号 */
    public enum MirrorType implements jp.ngt.ngtlib.item.SerializableItemType {
        PANE(0), CUBE_A6(21), CUBE_A20(23), CUBE_A33(25), CUBE_A46(27), CUBE_A60(29), CUBE_A73(31), CUBE_A86(33), CUBE_A100(35);

        private final int id;

        MirrorType(int id) {
            this.id = id;
        }

        @Override
        public int getId() {
            return this.id;
        }
    }

    private static Item find(String name) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("realtrainmodunofficial", name));
    }
}
