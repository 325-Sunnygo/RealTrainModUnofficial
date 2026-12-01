package jp.ngt.rtm.item;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** jp.ngt.rtm.RTMItem itemregister ( 1.21 Deferre */
public final class RTMItems {
    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(RealTrainModUnofficial.MODID);

    // Legacy behavior.
    public static final DeferredItem<ItemRail> ITEM_LARGE_RAIL =
            REGISTER.register("item_large_rail", () -> new ItemRail(new Item.Properties()));

    private RTMItems() {
    }
}
