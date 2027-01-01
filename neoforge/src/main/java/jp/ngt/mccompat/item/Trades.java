package jp.ngt.mccompat.item;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades.EnchantBookForEmeralds;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.entity.npc.VillagerTrades.TreasureMapForEmeralds;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;

import java.util.Optional;
import java.util.Random;

/** 1.12.2 の EntityVillager の取引 */
@SuppressWarnings("unused")
public final class Trades {
    private Trades() {
    }

    /** PriceInfo */
    public record PriceInfo(int func_76341_a, int func_76340_b) {
        /** getPrice */
        public int func_179412_a(Random random) { return this.func_76341_a >= this.func_76340_b ? this.func_76341_a : this.func_76341_a + random.nextInt(this.func_76340_b - this.func_76341_a + 1); }

        private static int of(PriceInfo price, RandomSource random) { return price == null ? 1 : price.func_76341_a >= price.func_76340_b ? price.func_76341_a : random.nextIntBetweenInclusive(price.func_76341_a, price.func_76340_b); }
    }

    private static MerchantOffer offer(ItemStack cost, ItemStack second, ItemStack result) {
        return new MerchantOffer(cost(cost), second.isEmpty() ? Optional.empty() : Optional.of(cost(second)), result, 7, 1, 0.05F);
    }

    private static ItemCost cost(ItemStack stack) { return new ItemCost(stack.getItem(), stack.getCount()); }

    /** 品物をエメラルドに */
    public static final class EmeraldForItems implements ItemListing {
        public Item field_179405_a;
        public PriceInfo field_179404_b;

        public EmeraldForItems(Item item, PriceInfo price) {
            this.field_179405_a = item;
            this.field_179404_b = price;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            return offer(new ItemStack(this.field_179405_a, PriceInfo.of(this.field_179404_b, random)), ItemStack.EMPTY, new ItemStack(Items.EMERALD));
        }
    }

    /** エメラルドで品物を。値段が負なら 1 個で何個も */
    public static final class ListItemForEmeralds implements ItemListing {
        public ItemStack field_179403_a;
        public PriceInfo field_179402_b;

        public ListItemForEmeralds(Item item, PriceInfo price) { this(new ItemStack(item), price); }

        public ListItemForEmeralds(ItemStack item, PriceInfo price) {
            this.field_179403_a = item;
            this.field_179402_b = price;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            int price = PriceInfo.of(this.field_179402_b, random);
            return offer(new ItemStack(Items.EMERALD, Math.max(price, 1)), ItemStack.EMPTY, this.field_179403_a.copyWithCount(price < 0 ? -price : 1));
        }
    }

    /** 品物とエメラルドで別の品物を */
    public static final class ItemAndEmeraldToItem implements ItemListing {
        public ItemStack field_179411_a, field_179410_c;
        public PriceInfo field_179409_b, field_179408_d;

        public ItemAndEmeraldToItem(Item buying, PriceInfo buyingPrice, Item selling, PriceInfo sellingPrice) {
            this.field_179411_a = new ItemStack(buying);
            this.field_179409_b = buyingPrice;
            this.field_179410_c = new ItemStack(selling);
            this.field_179408_d = sellingPrice;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            return offer(this.field_179411_a.copyWithCount(PriceInfo.of(this.field_179409_b, random)), new ItemStack(Items.EMERALD),
                this.field_179410_c.copyWithCount(PriceInfo.of(this.field_179408_d, random)));
        }
    }

    /** 付いた品物 */
    public static final class ListEnchantedItemForEmeralds implements ItemListing {
        public ItemStack field_179407_a;
        public PriceInfo field_179406_b;

        public ListEnchantedItemForEmeralds(Item item, PriceInfo price) {
            this.field_179407_a = new ItemStack(item);
            this.field_179406_b = price;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            var all = trader.registryAccess();
            ItemStack made = EnchantmentHelper.enchantItem(random, this.field_179407_a.copyWithCount(1), 5 + random.nextInt(15), all,
                all.registryOrThrow(Registries.ENCHANTMENT).getTag(EnchantmentTags.ON_TRADED_EQUIPMENT));
            return offer(new ItemStack(Items.EMERALD, PriceInfo.of(this.field_179406_b, random)), ItemStack.EMPTY, made);
        }
    }

    /** 本 */
    public static final class ListEnchantedBookForEmeralds implements ItemListing {
        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) { return new EnchantBookForEmeralds(1, EnchantmentTags.TRADEABLE).getOffer(trader, random); }
    }

    /** 宝の地図 */
    public static final class TreasureMap implements ItemListing {
        public PriceInfo field_190889_a;
        public String field_190890_b;
        public Holder<MapDecorationType> field_190891_c;

        public TreasureMap(PriceInfo price, String target, Holder<MapDecorationType> mark) {
            this.field_190889_a = price;
            this.field_190890_b = target;
            this.field_190891_c = mark;
        }

        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            String name = this.field_190890_b.equals("Mansion") ? "on_woodland_explorer_maps" : "on_ocean_explorer_maps";
            return new TreasureMapForEmeralds(PriceInfo.of(this.field_190889_a, random), TagKey.create(Registries.STRUCTURE, ResourceLocation.withDefaultNamespace(name)),
                "filled_map." + this.field_190890_b.toLowerCase(java.util.Locale.ROOT), this.field_190891_c, 7, 1).getOffer(trader, random);
        }
    }
}
