package jp.ngt.mccompat;

import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/** 1.7.10 scriptcompatibility player */
public final class PlayerCompat {
    private static final Map<Player, PlayerCompat> CACHE = new WeakHashMap<>();

    public final Player player;

    // === SRG (refresh update) ===
    public double field_70165_t;// posX
    public double field_70163_u;// posY
    public double field_70161_v;// posZ
    public double field_70169_q;// prevPosX
    public double field_70167_r;// prevPosY
    public double field_70166_s;// prevPosZ
    /** Entity.yOffset (1.7.10) 1.21 0 */
    public double field_70129_M;
    public float field_70177_z;// yaw
    public float field_70125_A;// pitch
    public double field_70159_w;// motionX
    public double field_70181_x;// motionY
    public double field_70179_y;// motionZ
    public int field_70173_aa;// ticksExisted
    /** 1.7.10 Entity.ridingEntity */
    public Object field_70154_o;
    public final InventoryCompat field_71071_by = new InventoryCompat();
    public WorldCompat field_70170_p;
    /** EntityPlayerMP.playerNetServerHandler (packetsend for) */
    public final ConnectionCompat field_71135_a = new ConnectionCompat();

    private PlayerCompat(Player player) {
        this.player = player;
        this.refresh();
    }

    /** player (player=null) */
    private PlayerCompat() {
        this.player = null;
        // refresh field_71071_by = func_70448_g…
    }

    /** mc.player null (world renderingpath ) for instance */
    public static final PlayerCompat EMPTY = new PlayerCompat();

    public static synchronized PlayerCompat of(Player player) {
        if (player == null) {
            return null;
        }
        PlayerCompat c = CACHE.get(player);
        if (c == null) {
            c = new PlayerCompat(player);
            CACHE.put(player, c);
        }
        return c;
    }

    /** / from Player */
    public static Player unwrap(Object obj) {
        if (obj instanceof PlayerCompat c) {
            return c.player;
        }
        if (obj instanceof Player p) {
            return p;
        }
        return null;
    }

    public void refresh() {
        if (this.player == null) {
            return; // EMPTY (空プレイヤー) は更新しない
        }
        this.field_70165_t = player.getX();
        this.field_70163_u = player.getY();
        this.field_70161_v = player.getZ();
        this.field_70169_q = player.xOld;
        this.field_70167_r = player.yOld;
        this.field_70166_s = player.zOld;
        this.field_70129_M = 0.0D;
        this.field_70177_z = player.getYRot();
        this.field_70125_A = player.getXRot();
        net.minecraft.world.phys.Vec3 vel = player.getDeltaMovement();
        this.field_70159_w = vel.x;
        this.field_70181_x = vel.y;
        this.field_70179_y = vel.z;
        this.field_70173_aa = player.tickCount;
        this.field_70154_o = player.getVehicle();
        if (this.field_70170_p == null || this.field_70170_p.getLevel() != player.level()) {
            this.field_70170_p = new WorldCompat(player.level());
        }
        this.field_71071_by.refresh(player);
    }

    // === SRG method (script directlycall) ===

    /** func_70078_a = mountEntity (1.7.10) null */
    public void func_70078_a(Object target) {
        if (target == null) {
            player.stopRiding();
        } else {
            net.minecraft.world.entity.Entity e = EntityCompatUtil.unwrapEntity(target);
            if (e != null) {
                player.startRiding(e, true);
            }
        }
    }

    /** func_184187_bx = getRidingEntity (1.12.2) */
    public Object func_184187_bx() {
        return player == null ? null : player.getVehicle();
    }

    public Object getRidingEntity() {
        return func_184187_bx();
    }

    /** func_70107_b = setPosition */
    public void func_70107_b(double x, double y, double z) {
        if (player != null) {
            player.setPos(x, y, z);
        }
    }

    /** func_184210_p = dismountRidingEntity (1.12) */
    public void func_184210_p() {
        player.stopRiding();
    }

    /** func_145782_y = getEntityId */
    public int func_145782_y() {
        return player.getId();
    }

    /** func_70005_c_ = getCommandSenderName */
    public String func_70005_c_() {
        return player.getName().getString();
    }

    /** func_70676_i = EntityLivingBase.getLookVec ( … */
    public jp.ngt.mccompat.Vec3Compat func_70676_i(float partialTicks) {
        if (player == null) {
            return new jp.ngt.mccompat.Vec3Compat(0.0D, 0.0D, 0.0D);
        }
        return new jp.ngt.mccompat.Vec3Compat(player.getViewVector(partialTicks));
    }

    @Override
    public String toString() {
        return "PlayerCompat[" + player.getName().getString() + "]";
    }

    /** 1.7.10 InventoryPlayer compatibility */
    public static final class InventoryCompat {
        /** currentItem ( ) */
        public int field_70461_c;
        /** mainInventory (36 ) */
        public final ItemStackCompat[] field_70462_a = new ItemStackCompat[36];

        /** 中身 */
        public Player player;

        void refresh(Player player) {
            this.player = player;
            this.field_70461_c = player.getInventory().selected;
            for (int i = 0; i < 36; i++) {
                net.minecraft.world.item.ItemStack stack = player.getInventory().getItem(i);
                this.field_70462_a[i] = stack.isEmpty() ? null : new ItemStackCompat(stack);
            }
        }

        /** func_70448_g = getCurrentItem ( item) */
        public ItemStackCompat func_70448_g() {
            int i = this.field_70461_c;
            return i >= 0 && i < this.field_70462_a.length ? this.field_70462_a[i] : null;
        }

        public ItemStackCompat getCurrentItem() {
            return this.func_70448_g();
        }

        /** func_70301_a = getStackInSlot(i) */
        public ItemStackCompat func_70301_a(int i) {
            return i >= 0 && i < this.field_70462_a.length ? this.field_70462_a[i] : null;
        }
    }
}
