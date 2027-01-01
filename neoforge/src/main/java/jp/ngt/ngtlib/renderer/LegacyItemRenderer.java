package jp.ngt.ngtlib.renderer;

import jp.ngt.mccompat.ItemStackCompat;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** 旧 RenderItem */
public final class LegacyItemRenderer {
    public static final LegacyItemRenderer INSTANCE=new LegacyItemRenderer();
    public float zLevel;
    public LegacyItemRenderer() {}
    /** zLevel, getInstance */
    public float getField_77023_b() { return zLevel; }
    public void setField_77023_b(float value) { zLevel=value; }
    public static LegacyItemRenderer getInstance() { return INSTANCE; }
    private static final ThreadLocal<net.minecraft.client.gui.GuiGraphics> GUI=new ThreadLocal<>();
    public static LegacyRenderState.Scope guiContext(net.minecraft.client.gui.GuiGraphics graphics) {
        var previous=GUI.get(); GUI.set(graphics);
        return ()->{ if(previous==null) GUI.remove(); else GUI.set(previous); };
    }
    public void renderItemIntoGUI(Object font,Object textureManager,Object item,int x,int y) { guiItem(font,item,x,y,false,false,null); }
    public void renderItemAndEffectIntoGUI(Object font,Object textureManager,Object item,int x,int y) { guiItem(font,item,x,y,true,false,null); }
    public void renderItemOverlayIntoGUI(Object font,Object textureManager,Object item,int x,int y,String text) { guiItem(font,item,x,y,true,true,text); }
    public void renderItemIntoGUI(Object item,int x,int y) { guiItem(null,item,x,y,false,false,null); }
    public void renderItemAndEffectIntoGUI(Object item,int x,int y) { guiItem(null,item,x,y,true,false,null); }
    private void guiItem(Object font,Object item,int x,int y,boolean effects,boolean decorations,String text) {
        ItemStack stack=ItemStackCompat.unwrap(item);
        if(stack==null || stack.isEmpty()) return;
        stack=stack.copy();
        if(!effects) stack.set(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE,false);
        var recorder=GLRecorder.active();
        if(recorder!=null) recorder.renderGuiItem(stack,x,y,decorations,text,font,zLevel);
        else {
            var graphics=GUI.get(); boolean own=graphics==null;
            if(own) { var minecraft=net.minecraft.client.Minecraft.getInstance(); graphics=new net.minecraft.client.gui.GuiGraphics(minecraft,minecraft.renderBuffers().bufferSource()); }
            drawGui(new GLRecorder.GuiItemDraw(stack,x,y,decorations,text,font,zLevel),graphics);
            if(own) graphics.flush();
        }
    }
    public void renderItemOverlayIntoGUI(Object font,Object textureManager,Object item,int x,int y) { renderItemOverlayIntoGUI(font,textureManager,item,x,y,null); }
    private static void drawGui(GLRecorder.GuiItemDraw draw,net.minecraft.client.gui.GuiGraphics graphics) {
        var minecraft=net.minecraft.client.Minecraft.getInstance();
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(0,0,draw.depth());
            if(draw.decorations()) graphics.renderItemDecorations(draw.font() instanceof net.minecraft.client.gui.Font font ? font : minecraft.font,draw.stack(),draw.x(),draw.y(),draw.text());
            else graphics.renderItem(draw.stack(),draw.x(),draw.y());
        } finally { graphics.pose().popPose(); }
    }
    public static void replayGui(GLRecorder.GuiItemDraw draw,com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffer) {
        var minecraft=net.minecraft.client.Minecraft.getInstance();
        var source=buffer instanceof net.minecraft.client.renderer.MultiBufferSource.BufferSource nativeSource ? nativeSource : minecraft.renderBuffers().bufferSource();
        var graphics=new net.minecraft.client.gui.GuiGraphics(minecraft,source);
        graphics.pose().mulPose(pose.last().pose());
        drawGui(draw,graphics); graphics.flush();
    }
    public static Object inventoryItem(Object source,int slot) {
        if(source instanceof Player player) source=player.getInventory();
        if(slot<0) return null;
        ItemStack stack;
        if(source instanceof Container inventory) {
            if(slot>=inventory.getContainerSize()) return null;
            stack=inventory.getItem(slot);
        } else if(source instanceof IItemHandler inventory) {
            if(slot>=inventory.getSlots()) return null;
            stack=inventory.getStackInSlot(slot);
        } else return null;
        return stack==null || stack.isEmpty() ? null : new ItemStackCompat(stack);
    }
    public void renderItem(Object entity,Object item,int pass) {
        ItemStack stack=ItemStackCompat.unwrap(item);
        GLRecorder recorder=GLRecorder.active();
        if(recorder!=null && stack!=null && !stack.isEmpty()) {
            int seed=entity instanceof net.minecraft.world.entity.Entity nativeEntity ? nativeEntity.getId() : 0;
            recorder.renderItem(stack,seed);
        }
    }

    /** TileEntityItemStackRenderer.instance, renderByItem */
    public static final LegacyItemRenderer field_147719_a = INSTANCE;
    public void func_179022_a(Object item) { this.renderItem(null, item, 0); }
    public void func_192838_a(Object item, float partialTicks) { this.renderItem(null, item, 0); }

    /** renderChest */
    public void func_147715_a(Object block, int meta, float brightness) {
        if (block instanceof net.minecraft.world.level.block.Block real) this.renderItem(null, new ItemStack(real), 0);
    }

    /** getItemModelMesher, shouldRenderItemIn3D, getItemModelWithOverrides */
    public Object func_175037_a() { return net.minecraft.client.Minecraft.getInstance().getItemRenderer().getItemModelShaper(); }
    public boolean func_175050_a(Object item) {
        ItemStack stack = ItemStackCompat.unwrap(item);
        return stack != null && !stack.isEmpty() && net.minecraft.client.Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(stack).isGui3d();
    }
    public Object func_184393_a(Object item, Object world, Object entity) {
        return net.minecraft.client.Minecraft.getInstance().getItemRenderer().getModel(ItemStackCompat.unwrap(item), jp.ngt.ngtlib.block.BlockUtil.toLevel(world),
            jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(entity) instanceof net.minecraft.world.entity.LivingEntity living ? living : null, 0);
    }

    /** renderItemOverlays */
    public void func_175030_a(Object font, Object item, int x, int y) { this.renderItemOverlayIntoGUI(font, null, item, x, y); }

    /** 1.7.10: renderWithColor, renderInFrame, renderIcon */
    public boolean field_77024_a = true;
    public static boolean field_82407_g;
    public void func_94149_a(int x, int y, Object icon, int width, int height) {
        float[] uv = jp.ngt.mccompat.gui.GuiDraw.uv(icon);
        jp.ngt.mccompat.gui.GuiDraw.quad(x, y, width, height, this.zLevel, uv[0], uv[1], uv[2], uv[3]);
    }
}
