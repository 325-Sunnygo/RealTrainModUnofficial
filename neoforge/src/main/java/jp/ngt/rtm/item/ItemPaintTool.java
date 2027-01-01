package jp.ngt.rtm.item;

import com.portofino.realtrainmodunofficial.ClientHooks;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.rtm.block.tileentity.TileEntityPaint;
import jp.ngt.rtm.item.PaintProperty.EnumPaintType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 塗装ツール。押し続けると塗れる */
public class ItemPaintTool extends Item {
    private static final double REACH = 7.0D;

    public ItemPaintTool() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            player.startUsingItem(hand);
        } else if (level.isClientSide) {
            ClientHooks.openPaintTool(player);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (level.isClientSide || !(entity instanceof Player player) || !player.mayBuild()) {
            return;
        }
        HitResult hit = player.pick(REACH, 1.0F, false);
        if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = block.getBlockPos();
            Vec3 at = block.getLocation().subtract(Vec3.atLowerCornerOf(pos));
            this.usePaintTool(stack, player, level, pos.getX(), pos.getY(), pos.getZ(), block.getDirection().get3DDataValue(),
                (float) at.x, (float) at.y, (float) at.z);
        }
    }

    public void onUsingTick(Object stack, Object player, int count) {
        LivingEntity user = (LivingEntity) jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(player);
        this.onUseTick(user.level(), user, jp.ngt.mccompat.ItemStackCompat.unwrap(stack), count);
    }

    /** サーバーのみ */
    public void usePaintTool(ItemStack stack, Player player, Level level, int x, int y, int z, int dir, float fx, float fy, float fz) {
        PaintProperty property = PaintProperty.getProperty(stack);
        int radius = Math.min(property.radius, 64);
        int[] face = BlockUtil.facing[dir];
        int bx = (int) (fx * 16.0F), by = (int) (fy * 16.0F), bz = (int) (fz * 16.0F);
        int rx = radius * (1 - Math.abs(face[0])), ry = radius * (1 - Math.abs(face[1])), rz = radius * (1 - Math.abs(face[2]));
        // 塗る面の厚み方向は広げない
        int cx = face[0] == 0 ? bx : 0, cy = face[1] == 0 ? by : 0, cz = face[2] == 0 ? bz : 0;
        for (int i = cx - rx >> 4; i <= cx + rx >> 4; ++i) {
            for (int j = cy - ry >> 4; j <= cy + ry >> 4; ++j) {
                for (int k = cz - rz >> 4; k <= cz + rz >> 4; ++k) {
                    paint(level, new BlockPos(x + i, y + j, z + k), dir, bx - (i << 4), by - (j << 4), bz - (k << 4), property);
                }
            }
        }
    }

    private static void paint(Level level, BlockPos wall, int dir, int px, int py, int pz, PaintProperty property) {
        if (!level.getBlockState(wall).isSolidRender(level, wall)) {
            return;
        }
        BlockPos pos = wall.relative(Direction.from3DDataValue(dir));
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            level.setBlock(pos, RealTrainModUnofficialBlocks.PAINT.get().defaultBlockState(), 3);
        }
        if (!(level.getBlockEntity(pos) instanceof TileEntityPaint paint)) {
            return;
        }
        int p1 = dir < 4 ? px : py, p2 = dir < 2 || dir > 3 ? pz : py;
        EnumPaintType type = EnumPaintType.values()[Math.clamp(property.type, 0, 4)];
        boolean circle = type == EnumPaintType.pen_circle || type == EnumPaintType.brush || type == EnumPaintType.eraser_circle;
        boolean eraser = type == EnumPaintType.eraser_circle || type == EnumPaintType.eraser_square;
        int r = property.radius - 1;
        for (int i = 0; i < 16; ++i) {
            for (int j = 0; j < 16; ++j) {
                int distance = (i - p1) * (i - p1) + (j - p2) * (j - p2);
                if (circle ? distance > r * r : Math.abs(i - p1) > r || Math.abs(j - p2) > r) {
                    continue;
                }
                if (eraser) {
                    paint.clearColor(i, j, dir);
                } else {
                    int alpha = property.alpha;
                    if (type == EnumPaintType.brush && r > 0) {
                        alpha -= alpha * distance / (r * r);
                    }
                    paint.setColor(property.color, alpha, i, j, dir);
                }
            }
        }
        paint.markDirty();
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }
}
