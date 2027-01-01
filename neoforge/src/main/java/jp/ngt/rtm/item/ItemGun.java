package jp.ngt.rtm.item;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import jp.ngt.mccompat.forge.Side;
import jp.ngt.ngtlib.event.TickProcessQueue;
import jp.ngt.ngtlib.util.PermissionManager;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.entity.EntityBullet;
import jp.ngt.rtm.item.ItemAmmunition.BulletType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/** 銃 */
public class ItemGun extends Item {
    public static final int INTERVAL = 2;
    public static final net.minecraft.sounds.SoundEvent GUN_SOUND = net.minecraft.sounds.SoundEvent.createVariableRangeEvent(
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rtm", "item.gun"));

    public final GunType gunType;

    public ItemGun(GunType par1) {
        super(new Properties().stacksTo(1).durability(par1.maxSize));
        this.gunType = par1;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (itemstack.getDamageValue() < itemstack.getMaxDamage()) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(itemstack);
        } else {
            if (!player.getAbilities().instabuild && !level.isClientSide()) {
                int i0 = this.setMagazine(player);
                if (i0 < itemstack.getMaxDamage()) {
                    itemstack.setDamageValue(i0);
                    // 抜いた弾倉は空
                    ItemStack empty = new ItemStack(this.getMagazineFromGunType());
                    empty.setDamageValue(itemstack.getMaxDamage());
                    player.spawnAtLocation(empty, 1.0F);
                }
            }
        }
        return InteractionResultHolder.pass(itemstack);
    }

    private int setMagazine(Player player) {
        Item magazineItem = this.getMagazineFromGunType();
        for (int i = 0; i < player.getInventory().items.size(); ++i) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() == magazineItem) {
                if (stack.getDamageValue() < stack.getMaxDamage()) {
                    player.getInventory().setItem(i, ItemStack.EMPTY);
                    return stack.getDamageValue();
                }
            }
        }
        return 1024;
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingUseDuration) {
        if (!(living instanceof Player player)) {
            return;
        }
        if (stack.getDamageValue() == stack.getMaxDamage()) {
            return;
        }
        if (this.onUsingGun(stack, level, player, remainingUseDuration)) {
            if (!player.getAbilities().instabuild && stack.isDamageableItem()) {
                stack.setDamageValue(stack.getDamageValue() + 1);
            }
        }
    }

    public void onUsingTick(Object stack, Object player, int count) {
        LivingEntity user = (LivingEntity) jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(player);
        this.onUseTick(user.level(), user, jp.ngt.mccompat.ItemStackCompat.unwrap(stack), count);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return this.gunType.useDuration;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    /** 撃ったら true */
    protected boolean onUsingGun(ItemStack itemstack, Level level, Player player, int count) {
        if (!this.firesAt(count)) {
            return false;
        }
        if (this.gunType == GunType.razer_gun) {
            return !level.isClientSide() && PermissionManager.INSTANCE.hasPermission(player, RTMCore.USE_RAZER) && this.shootRazer(player);
        }
        if (PermissionManager.INSTANCE.isLimited(RTMCore.USE_GUN) && !level.isClientSide() && !PermissionManager.INSTANCE.hasPermission(player, RTMCore.USE_GUN)) {
            return false;
        }
        if (!level.isClientSide()) {
            this.shoot(level, player, new EntityBullet(level, player, this.gunType.speed, this.gunType.bulletType));
            if (!player.getAbilities().instabuild) {
                player.spawnAtLocation(ItemAmmunition.create(RealTrainModUnofficialItems.BULLET_ITEM.get(),
                    this.gunType.bulletType.id * 4 + 2), 0.5F);
            }
        }
        return true;
    }

    /** 連射は 2 tick ごと */
    public boolean firesAt(int count) {
        return count % INTERVAL == 0 && (this.gunType.rapidFire || count >= this.gunType.useDuration);
    }

    /** 撃った次の tick */
    public boolean flashesAt(int count) {
        return count % INTERVAL > 0 && (this.gunType.rapidFire || count == this.gunType.useDuration - 1);
    }

    public boolean shootRazer(LivingEntity shooter) {
        TickProcessQueue.getInstance(Side.SERVER).add(new RazerBullet(shooter));
        return true;
    }

    public void shoot(Level level, LivingEntity shooter, EntityBullet bullet) {
        level.addFreshEntity(bullet);
        level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
            GUN_SOUND, SoundSource.MASTER, jp.ngt.rtm.RTMConfig.gunSoundVol, 1.0F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int max = stack.getMaxDamage();
        tooltip.add(Component.literal("Bullet:" + (max - stack.getDamageValue()) + "/" + max)
            .withStyle(ChatFormatting.GRAY));
    }

    public Item getMagazineFromGunType() {
        return switch (this.gunType) {
            case handgun -> RealTrainModUnofficialItems.MAGAZINE_HANDGUN_ITEM.get();
            case rifle -> RealTrainModUnofficialItems.MAGAZINE_RIFLE_ITEM.get();
            case autoloading_rifle -> RealTrainModUnofficialItems.MAGAZINE_ALR_ITEM.get();
            case sniper_rifle -> RealTrainModUnofficialItems.MAGAZINE_SR_ITEM.get();
            case smg -> RealTrainModUnofficialItems.MAGAZINE_SMG_ITEM.get();
            case amr -> RealTrainModUnofficialItems.MAGAZINE_AMR_ITEM.get();
            case razer_gun -> RealTrainModUnofficialItems.RAZER_GUN_ITEM.get();
        };
    }

    public enum GunType {
        handgun(BulletType.handgun_9mm, 10, 16, 4.5F, false),
        rifle(BulletType.rifle_7_62mm, 5, 16, 7.5F, false),
        autoloading_rifle(BulletType.rifle_7_62mm, 30, 6, 7.5F, true),
        sniper_rifle(BulletType.rifle_7_62mm, 10, 20, 7.5F, false),
        smg(BulletType.handgun_9mm, 30, 6, 4.5F, true),
        amr(BulletType.rifle_12_7mm, 10, 24, 9.0F, false),
        /** AE。弾倉は同じ銃 */
        razer_gun(BulletType.rifle_12_7mm, 10, 60, 150.0F, false);

        public final BulletType bulletType;
        public final int maxSize;
        public final int useDuration;
        public final float speed;
        public final boolean rapidFire;

        GunType(BulletType par1, int par2, int par3, float par4, boolean par5) {
            this.bulletType = par1;
            this.maxSize = par2;
            this.useDuration = par3;
            this.speed = par4;
            this.rapidFire = par5;
        }
    }
}
