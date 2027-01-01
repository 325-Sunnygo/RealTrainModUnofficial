package jp.ngt.ngtlib.network;

import io.netty.buffer.ByteBuf;
import jp.ngt.mccompat.EntityCompatUtil;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.mccompat.forge.ByteBufUtils;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.mccompat.tileentity.TileEntityCompat;
import jp.ngt.ngtlib.NGTCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** NBT を相手に読ませる */
public class PacketNBT implements IMessage {
    private static final byte Type_Entity = 0;
    private static final byte Type_TileEntity = 1;
    private static final byte Type_PlayerItem = 2;
    /** サーバーに書き込める距離 */
    private static final double REACH = 256.0D;

    public NBTTagCompound nbtData = new NBTTagCompound();

    public PacketNBT() {
    }

    /** target: Entity か TileEntity */
    public PacketNBT(Object target, boolean toClient) {
        if (EntityCompatUtil.unwrapEntity(target) instanceof Entity entity) {
            entity.saveWithoutId(this.nbtData.tag);
            this.header(Type_Entity, toClient);
            this.nbtData.tag.putInt("EntityId", entity.getId());
        } else {
            TileEntityCompat.func_145841_b(target, this.nbtData);
            this.tile(target, toClient);
        }
    }

    public PacketNBT(Object tileEntity, Object nbt, boolean toClient) {
        CompoundTag tag = NBTTagCompound.unwrap(nbt);
        if (tag == null) {
            throw new IllegalArgumentException("Expected NBT");
        }
        this.nbtData = nbt instanceof NBTTagCompound wrapper ? wrapper : new NBTTagCompound(tag);
        this.tile(tileEntity, toClient);
    }

    /** 手に持つアイテム */
    public PacketNBT(Object player, Object stack) {
        NBTTagCompound tag = new ItemStackCompat(ItemStackCompat.unwrap(stack)).func_77978_p();
        this.nbtData.tag.put("TagData", tag == null ? new CompoundTag() : tag.tag.copy());
        this.header(Type_PlayerItem, false);
        this.nbtData.tag.putInt("EntityId", PlayerCompat.unwrap(player).getId());
    }

    private void header(byte type, boolean toClient) {
        this.nbtData.tag.putBoolean("ToClient", toClient);
        this.nbtData.tag.putByte("DataType", type);
    }

    private void tile(Object target, boolean toClient) {
        if (!(target instanceof BlockEntity tile)) {
            throw new IllegalArgumentException("Expected TileEntity");
        }
        this.header(Type_TileEntity, toClient);
        this.nbtData.tag.putInt("XPos", tile.getBlockPos().getX());
        this.nbtData.tag.putInt("YPos", tile.getBlockPos().getY());
        this.nbtData.tag.putInt("ZPos", tile.getBlockPos().getZ());
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        ByteBufUtils.writeTag(buffer, this.nbtData);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.nbtData = ByteBufUtils.readTag(buffer);
    }

    /** sender: 画面側では null */
    void onGetPacket(Level world, ServerPlayer sender) {
        CompoundTag tag = this.nbtData.tag;
        if (world == null) {
            return;
        }
        switch (tag.getByte("DataType")) {
            case Type_Entity -> {
                Entity entity = world.getEntity(tag.getInt("EntityId"));
                if (entity != null && allowed(sender, entity.distanceToSqr(sender == null ? entity : sender),
                        BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))) {
                    entity.load(tag);
                }
            }
            case Type_TileEntity -> {
                BlockPos pos = new BlockPos(tag.getInt("XPos"), tag.getInt("YPos"), tag.getInt("ZPos"));
                BlockEntity tile = world.isLoaded(pos) ? world.getBlockEntity(pos) : null;
                if (tile != null && allowed(sender, sender == null ? 0.0D : sender.distanceToSqr(pos.getCenter()),
                        BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(tile.getType()))) {
                    TileEntityCompat.func_145839_a(tile, this.nbtData);
                    world.sendBlockUpdated(pos, tile.getBlockState(), tile.getBlockState(), 3);
                }
            }
            case Type_PlayerItem -> {
                if (sender != null && sender.getId() == tag.getInt("EntityId")) {
                    ItemStack stack = sender.getMainHandItem();
                    if (!stack.isEmpty() && allowed(sender, 0.0D, BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
                        new ItemStackCompat(stack).func_77982_d(new NBTTagCompound(tag.getCompound("TagData")));
                        sender.inventoryMenu.broadcastChanges();
                    }
                }
            }
            default -> {
            }
        }
    }

    /** サーバーの他の物は書き換えさせない */
    private static boolean allowed(Player sender, double distance, ResourceLocation id) {
        return sender == null || sender.hasPermissions(2)
            || distance <= REACH * REACH && com.portofino.realtrainmodunofficial.RealTrainModUnofficial.MODID.equals(id.getNamespace());
    }

    public static void sendToServer(Object target) {
        NGTCore.NETWORK_WRAPPER.sendToServer(new PacketNBT(target, false));
    }

    /** (プレイヤー, アイテム) か (TileEntity, NBT) */
    public static void sendToServer(Object target, Object data) {
        NGTCore.NETWORK_WRAPPER.sendToServer(PlayerCompat.unwrap(target) != null
            ? new PacketNBT(target, data) : new PacketNBT(target, data, false));
    }

    public static void sendToClient(Object target) {
        NGTCore.NETWORK_WRAPPER.sendToAll(new PacketNBT(target, true));
    }

    public static void sendTo(Object target, Object player) {
        NGTCore.NETWORK_WRAPPER.sendTo(new PacketNBT(target, true), player);
    }

    public static void sendToClient(Object target, Object player) {
        sendTo(target, player);
    }
}
