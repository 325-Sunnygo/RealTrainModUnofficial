package jp.ngt.rtm.electric;

/** jp.ngt.rtm.electric.Connection */
@SuppressWarnings("unused")
public class Connection {
    /** connection ( root) */
    public final boolean isRoot;
    public int x;
    public int y;
    public int z;
    public final ConnectionType type;
    /** model (ModelWire) */
    public final String wireName;

    private Object connectedObject;

    public Connection(boolean isRoot, int x, int y, int z, ConnectionType type, String wireName) {
        this.isRoot = isRoot;
        this.x = x;
        this.y = y;
        this.z = z;
        this.type = type == null ? ConnectionType.NONE : type;
        this.wireName = wireName == null ? "" : wireName;
    }

    /** isVisible: connection rendering */
    public boolean isVisible() {
        return this.type.isVisible;
    }

    /** getElectricalWiring: connection tile entity */
    public Object getElectricalWiring(Object world) {
        if (this.type != ConnectionType.WIRE && this.type != ConnectionType.TO_ENTITY) {
            return null;
        }
        net.minecraft.world.level.Level level = unwrapLevel(world);
        if (level == null) {
            return null;
        }
        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(this.x, this.y, this.z);
        if (this.type == ConnectionType.TO_ENTITY) {
            Object entity = jp.ngt.rtm.entity.EntityElectricalWiring.find(level, pos);
            if (entity != null) {
                this.connectedObject = entity;
                return entity;
            }
        }
        this.connectedObject = level.getBlockEntity(pos);
        return this.connectedObject;
    }

    /** getIProvideElectricity: */
    public IProvideElectricity getIProvideElectricity(Object world) {
        if (this.type != ConnectionType.DIRECT) {
            return null;
        }
        net.minecraft.world.level.Level level = unwrapLevel(world);
        if (level == null) {
            return null;
        }
        Object be = level.getBlockEntity(new net.minecraft.core.BlockPos(this.x, this.y, this.z));
        return be instanceof IProvideElectricity p ? p : null;
    }

    /** getPlayer: player */
    public net.minecraft.world.entity.player.Player getPlayer(Object world) {
        if (this.type != ConnectionType.TO_PLAYER) {
            return null;
        }
        net.minecraft.world.level.Level level = unwrapLevel(world);
        if (level == null) {
            return null;
        }
        // 線を手に持っている間だけ有効
        net.minecraft.world.entity.Entity e = level.getEntity(this.x);
        return e instanceof net.minecraft.world.entity.player.Player p
            && p.getMainHandItem().getItem() instanceof com.portofino.realtrainmodunofficial.item.WireItem ? p : null;
    }

    /** isAvailable: connection exists */
    public boolean isAvailable(Object world) {
        return switch (this.type) {
            case WIRE, TO_ENTITY -> this.getElectricalWiring(world) != null;
            case DIRECT -> true;
            case TO_PLAYER -> this.getPlayer(world) != null;
            case NONE -> false;
        };
    }

    private static net.minecraft.world.level.Level unwrapLevel(Object world) {
        if (world instanceof net.minecraft.world.level.Level level) {
            return level;
        }
        if (world instanceof jp.ngt.mccompat.WorldCompat compat) {
            return compat.getLevel();
        }
        return null;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Connection c
                && this.x == c.x && this.y == c.y && this.z == c.z && this.type == c.type;
    }

    @Override
    public int hashCode() {
        return (this.x * 31 + this.y) * 31 + this.z;
    }

    private jp.ngt.rtm.modelpack.state.ResourceState resourceState;

    /** (1.12.2) ワイヤーのモデル */
    public jp.ngt.rtm.modelpack.state.ResourceState getResourceState() {
        if (this.resourceState == null) {
            this.resourceState = new jp.ngt.rtm.modelpack.state.ResourceState(() -> this.wireName);
        }
        return this.resourceState;
    }

    public String getModelName() {
        return this.wireName;
    }

    public void writeToNBT(net.minecraft.nbt.CompoundTag nbt) {
        nbt.putBoolean("IsRoot", this.isRoot);
        nbt.putInt("x", this.x);
        nbt.putInt("y", this.y);
        nbt.putInt("z", this.z);
        nbt.putInt("type", this.type.id);
        nbt.putString("ModelName", this.wireName);
    }

    public static Connection readFromNBT(net.minecraft.nbt.CompoundTag nbt) {
        // IsRoot v34 front save
        boolean isRoot = !nbt.contains("IsRoot") || nbt.getBoolean("IsRoot");
        int type = nbt.getInt("type");
        String name = nbt.getString("ModelName");
        if (name.isEmpty()) {
            switch (type) {
                case 1, 50 -> name = "BasicWireBlack";
                case 2 -> {
                    name = "SimpleCatenary";
                    type = 1;
                }
                case 51 -> {
                    name = "SimpleCatenary";
                    type = 50;
                }
                default -> {
                }
            }
        }
        return new Connection(isRoot, nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z"),
                ConnectionType.getType(type), name);
    }

    public static java.util.List<Connection> readListFromNBT(net.minecraft.nbt.CompoundTag nbt) {
        java.util.List<Connection> out = new java.util.ArrayList<>();
        net.minecraft.nbt.ListTag list = nbt.getList("connections", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            out.add(readFromNBT(list.getCompound(i)));
        }
        return out;
    }

    public static void writeListToNBT(net.minecraft.nbt.CompoundTag nbt, java.util.List<Connection> list) {
        net.minecraft.nbt.ListTag tagList = new net.minecraft.nbt.ListTag();
        for (Connection c : list) {
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            c.writeToNBT(tag);
            tagList.add(tag);
        }
        nbt.put("connections", tagList);
    }

    public enum ConnectionType {
        NONE(0, false),
        WIRE(1, true),
        DIRECT(3, false),
        TO_ENTITY(4, true),
        TO_PLAYER(50, true);

        public final byte id;
        /** rendering */
        public final boolean isVisible;

        ConnectionType(int id, boolean isVisible) {
            this.id = (byte) id;
            this.isVisible = isVisible;
        }

        /** NBT from value WIRE ( ) */
        public static ConnectionType byId(byte id) {
            for (ConnectionType t : values()) {
                if (t.id == id) {
                    return t;
                }
            }
            return WIRE;
        }

        public static ConnectionType getType(int id) {
            for (ConnectionType t : values()) {
                if (t.id == id) {
                    return t;
                }
            }
            return NONE;
        }
    }
}
