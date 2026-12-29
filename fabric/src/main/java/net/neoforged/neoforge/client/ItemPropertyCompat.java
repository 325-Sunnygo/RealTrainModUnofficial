package net.neoforged.neoforge.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** バニラは 0〜1 に丸める関数しか受けないので、丸めない形で登録する。 */
public final class ItemPropertyCompat {
    private ItemPropertyCompat() {
    }

    public static void register(Item item, ResourceLocation id, ItemPropertyFunction function) {
        ItemProperties.register(item, id, new ClampedItemPropertyFunction() {
            @Override
            public float call(ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
                return function.call(stack, level, entity, seed);
            }

            @Override
            public float unclampedCall(ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
                return function.call(stack, level, entity, seed);
            }
        });
    }
}
