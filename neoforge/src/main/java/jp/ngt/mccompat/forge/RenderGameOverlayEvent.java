package jp.ngt.mccompat.forge;

import jp.ngt.mccompat.client.ScaledResolutionCompat;

import java.util.ArrayList;

/** 旧 RenderGameOverlayEvent */
@Cancelable
public class RenderGameOverlayEvent extends Event {
    public enum ElementType {
        ALL, HELMET, PORTAL, VIGNETTE, CROSSHAIRS, BOSSHEALTH, BOSSINFO, ARMOR, HEALTH, FOOD, AIR, HOTBAR, EXPERIENCE,
        TEXT, HEALTHMOUNT, JUMPBAR, CHAT, PLAYER_LIST, POTION_ICONS, SUBTITLES, FPS_GRAPH, DEBUG
    }

    public final float partialTicks;
    public final ScaledResolutionCompat resolution;
    public final int mouseX, mouseY;
    public final ElementType type;

    public RenderGameOverlayEvent(float partialTicks, ScaledResolutionCompat resolution) {
        this(partialTicks, resolution, 0, 0);
    }

    public RenderGameOverlayEvent(float partialTicks, ScaledResolutionCompat resolution, int mouseX, int mouseY) {
        this(partialTicks, resolution, mouseX, mouseY, null);
    }

    private RenderGameOverlayEvent(float partialTicks, ScaledResolutionCompat resolution, int mouseX, int mouseY, ElementType type) {
        this.partialTicks = partialTicks;
        this.resolution = resolution;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.type = type;
    }

    private RenderGameOverlayEvent(RenderGameOverlayEvent parent, ElementType type) {
        this(parent.partialTicks, parent.resolution, parent.mouseX, parent.mouseY, type);
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }

    public ScaledResolutionCompat getResolution() {
        return this.resolution;
    }

    public ElementType getType() {
        return this.type;
    }

    @Cancelable
    public static class Pre extends RenderGameOverlayEvent {
        public Pre(RenderGameOverlayEvent parent, ElementType type) {
            super(parent, type);
        }
    }

    public static class Post extends RenderGameOverlayEvent {
        public Post(RenderGameOverlayEvent parent, ElementType type) {
            super(parent, type);
        }

        @Override
        public boolean isCancelable() {
            return false;
        }
    }

    /** 左右の文字 */
    @Cancelable
    public static class Text extends Pre {
        public final ArrayList<String> left, right;

        public Text(RenderGameOverlayEvent parent, ArrayList<String> left, ArrayList<String> right) {
            super(parent, ElementType.TEXT);
            this.left = left;
            this.right = right;
        }

        public ArrayList<String> getLeft() {
            return this.left;
        }

        public ArrayList<String> getRight() {
            return this.right;
        }
    }
}
