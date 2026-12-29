package com.portofino.realtrainmodunofficial.script;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import org.openjdk.nashorn.api.scripting.AbstractJSObject;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory.*;

/**
 * 本家では別々のクラスだった設置物の TileEntity。RTMU では 1 つの BlockEntity なので、
 * {@code tile instanceof TileEntitySignal} を種別で判定する。
 */
final class LegacyTileType extends AbstractJSObject {
    private static final String BLOCK = "jp.ngt.rtm.block.tileentity.";
    private static final String ELECTRIC = "jp.ngt.rtm.electric.";
    private static final Map<String, LegacyTileType> TYPES = new HashMap<>();

    static {
        register(ELECTRIC + "TileEntitySignal", SIGNAL);
        register(ELECTRIC + "TileEntityInsulator", INSULATOR);
        register(ELECTRIC + "TileEntityConnector", CONNECTOR_INPUT, CONNECTOR_OUTPUT);
        register(ELECTRIC + "TileEntityConnectorBase", INSULATOR, CONNECTOR_INPUT, CONNECTOR_OUTPUT);
        register(ELECTRIC + "TileEntityElectricalWiring", INSULATOR, CONNECTOR_INPUT, CONNECTOR_OUTPUT);
        register(ELECTRIC + "TileEntitySpeaker", SPEAKER);
        register(ELECTRIC + "TileEntityTicketVendor", TICKET_VENDOR);
        register(BLOCK + "TileEntityCrossingGate", CROSSING);
        register(BLOCK + "TileEntityLight", LIGHT);
        register(BLOCK + "TileEntityPoint", POINT);
        register(BLOCK + "TileEntityTurnstile", TICKET_GATE);
        register(BLOCK + "TileEntityMachineBase", CROSSING, LIGHT, POINT, TICKET_GATE, SPEAKER, TICKET_VENDOR);
        register(BLOCK + "TileEntityFluorescent", FLUORESCENT);
        register(BLOCK + "TileEntityPipe", PIPE);
        register(BLOCK + "TileEntityPlantOrnament", PLANT);
        register(BLOCK + "TileEntityPole", OVERHEAD_LINE_POLE);
        // 本家 TileEntityScaffoldStairs は TileEntityScaffold の子クラス
        register(BLOCK + "TileEntityScaffold", SCAFFOLD, STAIR);
        register(BLOCK + "TileEntityScaffoldStairs", STAIR);
        register(BLOCK + "TileEntityOrnament", FLUORESCENT, PIPE, PLANT, OVERHEAD_LINE_POLE, SCAFFOLD, STAIR);
        register(BLOCK + "TileEntityFlag", FLAG);
        register(BLOCK + "TileEntityRailroadSign", RAILROAD_SIGN);
        register(BLOCK + "TileEntitySignBoard", SIGNBOARD);
    }

    private final Set<InstalledObjectCategory> categories;

    private LegacyTileType(Set<InstalledObjectCategory> categories) {
        this.categories = categories;
    }

    private static void register(String name, InstalledObjectCategory first, InstalledObjectCategory... rest) {
        TYPES.put(name, new LegacyTileType(EnumSet.of(first, rest)));
    }

    static LegacyTileType find(String fqn) {
        return TYPES.get(fqn);
    }

    @Override
    public boolean isFunction() {
        return true;
    }

    @Override
    public boolean isInstance(Object value) {
        return value instanceof InstalledObjectBlockEntity tile && this.categories.contains(tile.getCategory());
    }

    @Override
    public Object getMember(String name) {
        return "class".equals(name) ? InstalledObjectBlockEntity.class : null;
    }
}
