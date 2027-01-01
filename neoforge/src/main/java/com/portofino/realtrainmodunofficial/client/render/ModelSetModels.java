package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.portofino.realtrainmodunofficial.cargo.CargoDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.npc.NpcDefinition;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import jp.ngt.rtm.render.ModelObject;

/** ModelSet から、描画に使っている ModelObject を引く */
public final class ModelSetModels {
    private static final ModelObject EMPTY = new ModelObject();

    private ModelSetModels() {
    }

    /** 描画スレッド以外では空のモデル */
    public static ModelObject body(Object definition) {
        if (!RenderSystem.isOnRenderThread()) return EMPTY;
        return object(switch (definition) {
            case InstalledObjectDefinition object -> PackModels.of(object);
            case VehicleDefinition vehicle -> PackModels.of(vehicle, vehicle.getModel(), vehicle::getModelSet, PackModels.Kind.VEHICLE);
            case RailDefinition rail -> PackModels.of(rail, rail.getModel(), rail::getModelSet, PackModels.Kind.RAIL);
            case CargoDefinition cargo -> PackModels.of(cargo, cargo.getModel(), cargo::getModelSet, PackModels.Kind.OBJECT);
            case NpcDefinition npc when npc.hasModel() -> PackModels.of(npc, npc.getModel(), npc::getModelSet, PackModels.Kind.OBJECT);
            case null, default -> null;
        });
    }

    /** 前と後ろの台車 */
    public static ModelObject[] bogies(Object definition) {
        if (!(definition instanceof VehicleDefinition vehicle) || !RenderSystem.isOnRenderThread()) return new ModelObject[]{EMPTY, EMPTY};
        ModelObject[] models = new ModelObject[2];
        for (int i = 0; i < 2; i++) {
            var spec = vehicle.getBogieModel(i);
            models[i] = object(PackModels.of(spec, spec, vehicle::getModelSet, PackModels.Kind.BOGIE));
        }
        return models;
    }

    private static ModelObject object(PackModel model) {
        return model == null ? EMPTY : model.object;
    }
}
