package net.neoforged.neoforge.client.extensions;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;

/** NeoForge が BakedModel に足しているメソッド。 */
public interface IBakedModelExtension {
    default BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
        BakedModel self = (BakedModel) this;
        self.getTransforms().getTransform(context).apply(leftHand, pose);
        return self;
    }
}
