package jp.ngt.rtm.entity.train.parts;

import com.portofino.realtrainmodunofficial.cargo.CargoDefinition;
import jp.ngt.rtm.entity.RTMEntities;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** jp.ngt.rtm.entity.train.parts.EntityConta */
public class EntityContainer extends EntityCargoWithModel implements Container {
    public static final int SLOTS = 6 * 9;
    public static final int STACK_LIMIT = 1024;

    private final NonNullList<ItemStack> containerSlots = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

    public EntityContainer(EntityType<? extends EntityContainer> type, Level level) {
        super(type, level);
    }

    public EntityContainer(Level level) {
        this(RTMEntities.CONTAINER.get(), level);
    }

    @Override
    protected CargoDefinition.Kind getKind() {
        return CargoDefinition.Kind.CONTAINER;
    }

    @Override
    protected void readCargoFromNBT(CompoundTag nbt) {
        super.readCargoFromNBT(nbt);
        this.containerSlots.clear();
        ListTag list = nbt.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            int slot = tag.getByte("Slot");
            if (slot >= 0 && slot < SLOTS) {
                ItemStack stack = ItemStack.parseOptional(this.registryAccess(), tag);
                if (!stack.isEmpty() && tag.contains("StackCount")) {
                    stack.setCount(Math.min(tag.getInt("StackCount"), STACK_LIMIT));
                }
                this.containerSlots.set(slot, stack);
            }
        }
    }

    @Override
    protected void writeCargoToNBT(CompoundTag nbt) {
        super.writeCargoToNBT(nbt);
        ListTag list = new ListTag();
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = this.containerSlots.get(i);
            if (!stack.isEmpty()) {
                CompoundTag tag = new CompoundTag();
                tag.putByte("Slot", (byte) i);
                // 1.21 のアイテムは 99 個までしか保存できないので、個数は別に持つ
                tag.putInt("StackCount", stack.getCount());
                list.add(stack.copyWithCount(1).save(this.registryAccess(), tag));
            }
        }
        nbt.put("Items", list);
    }

    /** processInitialInteract: item right up */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        InteractionResult parent = super.interact(player, hand);
        if (parent != InteractionResult.PASS) {
            return parent;
        }

        ItemStack held = player.getItemInHand(hand);
        if (this.isIndependent && held.getItem() instanceof jp.ngt.rtm.item.ItemCargo
            && jp.ngt.rtm.item.ItemCargo.getVariant(held) == 0) {
            return this.stackOnTop(player, hand, held);
        }

        // 本家は攻撃した人のいないダメージを渡すので、バールでは壊れない (中も開かない)
        if (this.isIndependent && held.is(com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.CROWBAR_ITEM.get())) {
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }

        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        player.openMenu(new net.minecraft.world.SimpleMenuProvider(
            (id, inv, p) -> new com.portofino.realtrainmodunofficial.menu.CargoContainerMenu(id, inv, this),
            net.minecraft.network.chat.Component.translatable(
                "entity.realtrainmodunofficial.rtm_container")));
        return InteractionResult.CONSUME;
    }

    /** 上にすき間なく積まれている物があれば一番上へ、無ければこの上に置く */
    private InteractionResult stackOnTop(Player player, InteractionHand hand, ItemStack held) {
        float height = heightOf(this.getDefinition());
        CargoDefinition heldModel = com.portofino.realtrainmodunofficial.cargo.CargoRegistry.getById(
            jp.ngt.rtm.item.ItemCargo.getModelId(held));
        double bottom = this.getY() + height;
        EntityCargo top = null;
        for (Entity entity : this.level().getEntities(player, new AABB(this.getX() - 1.5D, bottom, this.getZ() - 1.5D,
                this.getX() + 1.5D, bottom + heightOf(heldModel), this.getZ() + 1.5D))) {
            if (entity != this && entity instanceof EntityCargo other && other.isIndependent
                    && (top == null || other.getY() > top.getY())) {
                top = other;
            }
        }
        // 下向きには渡さない (互いに渡し合って終わらなくなる)
        if (top != null && top.getY() > this.getY()) {
            return top.interact(player, hand);
        }
        if (!this.level().isClientSide()) {
            EntityContainer cargo = new EntityContainer(this.level());
            cargo.initPlaced(held.copyWithCount(1));
            cargo.moveTo(this.getX(), bottom, this.getZ(), this.getYRot(), 0.0F);
            cargo.setModelId(jp.ngt.rtm.item.ItemCargo.getModelId(held));
            cargo.readCargoFromItem();
            this.level().addFreshEntity(cargo);
            held.shrink(1);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    private static float heightOf(CargoDefinition definition) {
        return definition == null ? 2.5F : definition.getContainerHeight();
    }

    // ───── Container ─────

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.containerSlots) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int getMaxStackSize() {
        return STACK_LIMIT;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return STACK_LIMIT;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.containerSlots.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = ContainerHelper.removeItem(this.containerSlots, slot, amount);
        if (!stack.isEmpty()) {
            this.setChanged();
        }
        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.containerSlots, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.containerSlots.set(slot, stack);
        stack.limitSize(this.getMaxStackSize());
        this.setChanged();
    }

    @Override
    public void setChanged() {
        // item return ( )
        this.writeCargoToItem();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.isAlive() && player.distanceToSqr(this) < 64.0D;
    }

    @Override
    public void clearContent() {
        this.containerSlots.clear();
    }

    /** getCollisionBox: train bogie from */
    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
