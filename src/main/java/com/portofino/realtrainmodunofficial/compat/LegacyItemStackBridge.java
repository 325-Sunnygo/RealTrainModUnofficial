package com.portofino.realtrainmodunofficial.compat;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Locale;

public final class LegacyItemStackBridge {
    public static final String LEGACY_MODEL_NAME = "ModelName";
    public static final String LEGACY_STATE = "State";
    public static final String LEGACY_DATA_MAP = "DataMap";
    public static final String LEGACY_DATA_LIST = "DataList";
    public static final String LEGACY_DATA_MAP_ARG = "LegacyDataMapArg";
    public static final String LEGACY_STATE_NAME = "Name";
    public static final String LEGACY_STATE_COLOR = "Color";

    private LegacyItemStackBridge() {
    }

    /** unregister (trainitem rear item return) */
    public static void clearSelection(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        stack.set(RealTrainModUnofficialComponents.SELECTED_MODEL_ID.get(), "");
        stack.set(RealTrainModUnofficialComponents.SELECTED_MODEL_DATA_MAP.get(), "");
        CompoundTag tag = getLegacyCustomData(stack);
        tag.remove(LEGACY_MODEL_NAME);
        tag.remove(LEGACY_DATA_MAP_ARG);
        tag.remove(LEGACY_STATE);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    public static String getSelectedModelId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        String modern = stack.get(RealTrainModUnofficialComponents.SELECTED_MODEL_ID.get());
        if (!isBlank(modern)) {
            return modern;
        }
        CompoundTag tag = getLegacyCustomData(stack);
        return tag.contains(LEGACY_MODEL_NAME, Tag.TAG_STRING) ? tag.getString(LEGACY_MODEL_NAME) : "";
    }

    public static String getSelectedDataMap(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        String modern = stack.getOrDefault(RealTrainModUnofficialComponents.SELECTED_MODEL_DATA_MAP.get(), "");
        if (!isBlank(modern)) {
            return modern;
        }
        CompoundTag tag = getLegacyCustomData(stack);
        if (tag.contains(LEGACY_DATA_MAP_ARG, Tag.TAG_STRING)) {
            return tag.getString(LEGACY_DATA_MAP_ARG);
        }
        return extractLegacyDataMapArg(tag);
    }

    public static void setSelectedModelData(ItemStack stack, String modelId, String dataMapValue) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        String safeModelId = modelId == null ? "" : modelId;
        String safeDataMap = dataMapValue == null ? "" : dataMapValue;
        stack.set(RealTrainModUnofficialComponents.SELECTED_MODEL_ID.get(), safeModelId);
        stack.set(RealTrainModUnofficialComponents.SELECTED_MODEL_DATA_MAP.get(), safeDataMap);

        CompoundTag tag = getLegacyCustomData(stack);
        if (!safeModelId.isBlank()) {
            tag.putString(LEGACY_MODEL_NAME, safeModelId);
        }
        if (!safeDataMap.isBlank()) {
            tag.putString(LEGACY_DATA_MAP_ARG, safeDataMap);
            writeLegacyStateArg(tag, safeDataMap);
        }
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    /** GuiSelectModel (State.Name) color (State.C */
    public static void setSelectedModelData(ItemStack stack, String modelId, String dataMapValue,
                                            String customName, int color) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        setSelectedModelData(stack, modelId, dataMapValue);
        CompoundTag tag = getLegacyCustomData(stack);
        CompoundTag state = tag.contains(LEGACY_STATE, Tag.TAG_COMPOUND)
            ? tag.getCompound(LEGACY_STATE)
            : new CompoundTag();
        String safeName = (customName == null || customName.isBlank()) ? "no_name" : customName;
        state.putString(LEGACY_STATE_NAME, safeName);
        state.putInt(LEGACY_STATE_COLOR, color);
        tag.put(LEGACY_STATE, state);
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
    }

    /** State.Name ( ) set / "no_name" "" return */
    public static String getSelectedCustomName(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        CompoundTag tag = getLegacyCustomData(stack);
        if (!tag.contains(LEGACY_STATE, Tag.TAG_COMPOUND)) {
            return "";
        }
        String name = tag.getCompound(LEGACY_STATE).getString(LEGACY_STATE_NAME);
        return (name == null || name.isBlank() || "no_name".equals(name)) ? "" : name;
    }

    /** State.Color (originalcolor) set 0xFFFFFF */
    public static int getSelectedColor(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0xFFFFFF;
        }
        CompoundTag tag = getLegacyCustomData(stack);
        if (!tag.contains(LEGACY_STATE, Tag.TAG_COMPOUND)) {
            return 0xFFFFFF;
        }
        CompoundTag state = tag.getCompound(LEGACY_STATE);
        return state.contains(LEGACY_STATE_COLOR, Tag.TAG_ANY_NUMERIC)
            ? state.getInt(LEGACY_STATE_COLOR) : 0xFFFFFF;
    }

    private static CompoundTag getLegacyCustomData(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static String extractLegacyDataMapArg(CompoundTag tag) {
        if (!tag.contains(LEGACY_STATE, Tag.TAG_COMPOUND)) {
            return "";
        }
        CompoundTag state = tag.getCompound(LEGACY_STATE);
        if (!state.contains(LEGACY_DATA_MAP, Tag.TAG_COMPOUND)) {
            return "";
        }
        ListTag list = state.getCompound(LEGACY_DATA_MAP).getList(LEGACY_DATA_LIST, Tag.TAG_COMPOUND);
        if (list.isEmpty()) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            String name = entry.getString("Name");
            var value = jp.ngt.rtm.modelpack.state.DataEntry.fromNBT(entry, 3);
            if (name.isBlank() || value == null) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(',');
            }
            builder.append(jp.ngt.rtm.modelpack.state.DataMap.getNamespacedKey(entry.getString("Namespace"), name))
                .append("=(").append(value.getTypeName()).append(')').append(value);
        }
        return builder.toString();
    }

    private static void writeLegacyStateArg(CompoundTag tag, String dataMapValue) {
        CompoundTag state = tag.contains(LEGACY_STATE, Tag.TAG_COMPOUND)
            ? tag.getCompound(LEGACY_STATE)
            : new CompoundTag();
        if (!state.contains(LEGACY_STATE_NAME, Tag.TAG_STRING)) {
            state.putString(LEGACY_STATE_NAME, "no_name");
        }
        if (!state.contains("Color", Tag.TAG_ANY_NUMERIC)) {
            state.putInt("Color", 0xFFFFFF);
        }
        CompoundTag dataMap = state.contains(LEGACY_DATA_MAP, Tag.TAG_COMPOUND)
            ? state.getCompound(LEGACY_DATA_MAP)
            : new CompoundTag();
        ListTag list = new ListTag();
        var values = new jp.ngt.rtm.modelpack.state.DataMap();
        values.setArg(dataMapValue, true);
        list.addAll(values.writeToNBT().getList(LEGACY_DATA_LIST, Tag.TAG_COMPOUND));
        dataMap.put(LEGACY_DATA_LIST, list);
        state.put(LEGACY_DATA_MAP, dataMap);
        tag.put(LEGACY_STATE, state);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
