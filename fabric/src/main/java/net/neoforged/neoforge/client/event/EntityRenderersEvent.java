package net.neoforged.neoforge.client.event;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.Event;

/** レンダラーの登録 */
public abstract class EntityRenderersEvent extends Event {

    public static class RegisterRenderers extends EntityRenderersEvent {
        public <T extends Entity> void registerEntityRenderer(
                EntityType<? extends T> type, EntityRendererProvider<T> provider) {
            net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(type, provider);
        }

        /** 親クラス用のレンダラーも登録できる */
        @SuppressWarnings({"unchecked", "rawtypes"})
        public <T extends BlockEntity> void registerBlockEntityRenderer(
                BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> provider) {
            net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry
                .register((BlockEntityType) type, (BlockEntityRendererProvider) provider);
        }
    }
}
