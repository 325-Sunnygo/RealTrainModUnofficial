package com.portofino.realtrainmodunofficial.cargo;

import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** ( / ) */
public class CargoDefinition {

    public enum Kind {
        /** RTMResource.CONTAINER (item_cargo 0) */
        CONTAINER,
        /** RTMResource.FIREARM (item_cargo 1) */
        FIREARM
    }

    private final String id;
    private final String displayName;
    private final String packName;
    private final Kind kind;
    private final String modelFile;
    private final Map<String, String> textureOverrides;
    private final String buttonTexture;
    private final boolean doCulling;

    // --- ---
    private final float containerWidth;
    private final float containerHeight;
    private final float containerLength;

    // --- ---
    private final Vec3 muzzlePos;
    private final Vec3 playerPos;
    private final float[] yawRange;
    private final float[] pitchRange;
    private final String bulletType;
    /** modelPartsN/Y/X/Barrel pos position */
    private Vec3 partsPosN = Vec3.ZERO;
    private Vec3 partsPosY = Vec3.ZERO;
    private Vec3 partsPosX = Vec3.ZERO;
    private Vec3 partsPosBarrel = Vec3.ZERO;
    /** 各可動部のオブジェクト名 (N, Y, X, Barrel の順) */
    private java.util.List<Set<String>> partsObjects = java.util.List.of(Set.of(), Set.of(), Set.of(), Set.of());
    private float rotationSpeedY;
    private float rotationSpeedX;
    private float recoil;
    private boolean fpvMode;

    /** パックが無い火砲の代わり (本家 FirearmConfig.getDummyConfig) */
    public static final CargoDefinition DUMMY_FIREARM = new CargoDefinition("DummyFirearm", "DummyFirearm", "",
        Kind.FIREARM, "", Map.of(), "", true, 0.0F, 0.0F, 0.0F, null, null, null, null, "");

    public CargoDefinition(String id, String displayName, String packName, Kind kind,
                           String modelFile, Map<String, String> textureOverrides,
                           String buttonTexture, boolean doCulling,
                           float containerWidth, float containerHeight, float containerLength,
                           Vec3 muzzlePos, Vec3 playerPos, float[] yawRange, float[] pitchRange,
                           String bulletType) {
        this.id = id;
        this.displayName = displayName;
        this.packName = packName;
        this.kind = kind;
        this.modelFile = modelFile;
        this.textureOverrides = textureOverrides == null ? Map.of() : Map.copyOf(textureOverrides);
        this.buttonTexture = buttonTexture == null ? "" : buttonTexture;
        this.doCulling = doCulling;
        this.containerWidth = containerWidth;
        this.containerHeight = containerHeight;
        this.containerLength = containerLength;
        this.muzzlePos = muzzlePos == null ? new Vec3(0.0D, 0.0D, 5.0D) : muzzlePos;
        this.playerPos = playerPos == null ? new Vec3(0.0D, 2.0D, -1.0D) : playerPos;
        this.yawRange = yawRange == null || yawRange.length != 2 ? new float[2] : yawRange;
        this.pitchRange = pitchRange == null || pitchRange.length != 2 ? new float[2] : pitchRange;
        this.bulletType = bulletType == null ? "" : bulletType;
    }

    /** 本家 ResourceConfig.tags: 選択画面の検索語 */
    private String tags = "";

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags == null ? "" : tags;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getPackName() { return packName; }
    public Kind getKind() { return kind; }
    public String getModelFile() { return modelFile; }
    public Map<String, String> getTextureOverrides() { return textureOverrides; }
    public String getButtonTexture() { return buttonTexture; }
    public boolean isDoCulling() { return doCulling; }
    public float getContainerWidth() { return containerWidth; }
    public float getContainerHeight() { return containerHeight; }
    public float getContainerLength() { return containerLength; }
    public Vec3 getMuzzlePos() { return muzzlePos; }
    public Vec3 getPlayerPos() { return playerPos; }
    public float[] getYawRange() { return yawRange; }
    public float[] getPitchRange() { return pitchRange; }
    public String getBulletType() { return bulletType; }
    public Vec3 getPartsPosN() { return partsPosN; }
    public Vec3 getPartsPosY() { return partsPosY; }
    public Vec3 getPartsPosX() { return partsPosX; }
    public Vec3 getPartsPosBarrel() { return partsPosBarrel; }
    public Set<String> getPartsObjects(int index) { return partsObjects.get(index); }
    public float getRotationSpeedY() { return rotationSpeedY; }
    public float getRotationSpeedX() { return rotationSpeedX; }
    public float getRecoil() { return recoil; }
    public boolean isFpvMode() { return fpvMode; }

    public void setFirearmParts(Vec3 n, Vec3 y, Vec3 x, Vec3 barrel) {
        this.partsPosN = n;
        this.partsPosY = y;
        this.partsPosX = x;
        this.partsPosBarrel = barrel;
    }

    public void setFirearmObjects(java.util.List<java.util.List<String>> objects) {
        this.partsObjects = objects.stream().map(names -> names.stream()
            .map(name -> name.trim().toLowerCase(Locale.ROOT)).collect(Collectors.toUnmodifiableSet())).toList();
    }

    public void setFirearmMotion(float speedY, float speedX, float recoil, boolean fpvMode) {
        this.rotationSpeedY = speedY;
        this.rotationSpeedX = speedX;
        this.recoil = recoil;
        this.fpvMode = fpvMode;
    }
}
