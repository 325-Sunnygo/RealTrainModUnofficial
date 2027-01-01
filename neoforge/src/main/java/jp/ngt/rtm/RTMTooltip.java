package jp.ngt.rtm;

import com.portofino.realtrainmodunofficial.entity.CarEntity;
import jp.ngt.ngtlib.util.Usage;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.parts.EntityArtillery;
import jp.ngt.rtm.entity.vehicle.EntityVehicle;

/** 使い方の説明 (1.12.2) */
public final class RTMTooltip {
    public static final String TICKET_REMAINING = "tooltip.item.ticket.remaining";
    public static final String TICKET_ENTERED = "tooltip.item.ticket.entered";
    public static final String WRENCH_PREFIX = "tooltip.item.wrench.prefix";
    public static final String WRENCH_MODE = "tooltip.item.wrench.mode_";

    private static final int[] OBJECT_IDS = {0, 1, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 16, 17, 19, 20, 21, 22};
    private static final String[] OBJECTS = {"fluorescent", "plant", "insulator", "pipe", "crossing", "rrs", "signal", "connector_in", "connector_out", "atc",
        "train_detector", "turnstile", "bumping_post", "linepole", "point", "signboard", "light", "flag", "stair", "scaffold"};

    private RTMTooltip() {
    }

    public static void init() {
        // 先に合った物が出るので乗り物から
        add(EntityTrainBase.class, -1, "entity.train");
        add(EntityVehicle.class, -1, "entity.vehicle");
        add(CarEntity.class, -1, "entity.vehicle");
        add(EntityArtillery.class, -1, "entity.artillery");
        add(RTMBlock.movingMachine, 0, "block.moving_machine.1", "block.moving_machine.2");
        add(RTMBlock.movingMachine, 1, "block.moving_machine.1", "block.vehicle_generator.2");
        add(RTMBlock.marker, -1, "block.marker.put", "block.marker.setting");
        add(RTMBlock.markerSwitch, -1, "block.marker_switch.1", "block.marker_switch.2", "block.marker_switch.3", "block.marker_switch.4", "block.marker_switch.5");
        String[] converters = {"rs_in", "rs_out", "increment", "decrement", "wireless"};
        for (int i = 0; i < converters.length; i++) {
            add(RTMBlock.signalConverter, i, "block.signal_converter." + converters[i]);
        }
        add(RTMBlock.trainWorkBench, 0, "block.rtm_workbench");
        add(RTMBlock.trainWorkBench, 1, "block.rail_workbench");
        add(RTMBlock.slot, -1, "block.slot");
        for (int i = 0; i < OBJECTS.length; i++) {
            add(RTMItem.installedObject, OBJECT_IDS[i], "item.istlobj." + OBJECTS[i]);
        }
        add(RTMItem.itemtrain, -1, "item.train.put", "item.train.select", "item.train.ride", "item.train.getoff", "item.train.menu",
            "item.train.acceleration", "item.train.decceleration", "item.train.horn", "item.train.chime", "item.train.ats");
        add(RTMItem.itemMotorman, 0, "item.motorman");
        add(RTMItem.itemMotorman, 1, "item.npc");
        add(RTMItem.itemCargo, 0, "item.cargo.container");
        add(RTMItem.itemCargo, 1, "item.cargo.firearm");
        add(RTMItem.itemCargo, 2, "item.cargo.tie");
        add(RTMItem.itemLargeRail, -1, "item.rail");
        add(RTMItem.itemVehicle, 0, "item.vehicle.car.1", "item.vehicle.car.2");
        add(RTMItem.itemVehicle, 1, "item.vehicle.ship.1", "item.vehicle.ship.2");
        add(RTMItem.itemVehicle, 2, "item.vehicle.plane.1", "item.vehicle.plane.2");
        add(RTMItem.itemWire, -1, "item.wire");
        add(RTMItem.paintTool, -1, "item.paint_tool");
    }

    private static void add(Object key, int meta, String... names) {
        String[] messages = new String[names.length];
        for (int i = 0; i < names.length; i++) {
            messages[i] = "usage." + names[i];
        }
        Usage.INSTANCE.add(key, meta, messages);
    }
}
