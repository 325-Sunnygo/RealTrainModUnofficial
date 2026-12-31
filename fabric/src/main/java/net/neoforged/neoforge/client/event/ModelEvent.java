package net.neoforged.neoforge.client.event;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.bus.api.Event;

import java.util.Map;

/** できたモデルの差し替え */
public abstract class ModelEvent extends Event {

    public static class ModifyBakingResult extends ModelEvent {
        private final Map<ModelResourceLocation, BakedModel> models;

        public ModifyBakingResult(Map<ModelResourceLocation, BakedModel> models) {
            this.models = models;
        }

        /** setValue で差し替える */
        public Map<ModelResourceLocation, BakedModel> getModels() {
            return this.models;
        }
    }
}
