package jp.ngt.mccompat.forge;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Forge の FluidRegistry, Fluid, FluidStack */
@SuppressWarnings("unused")
public final class FluidRegistry {
    public static final int BUCKET_VOLUME = 1000;
    private static final Map<String, Kind> KINDS = new HashMap<>();
    public static final Kind WATER = new Kind("water", net.minecraft.world.level.material.Fluids.WATER, 0, 1000, 300, 1000);
    public static final Kind LAVA = new Kind("lava", net.minecraft.world.level.material.Fluids.LAVA, 15, 3000, 1300, 6000);

    private FluidRegistry() {
    }

    /** Fluid */
    public static final class Kind {
        private final String name;
        private final Fluid fluid;
        private final int luminosity, density, temperature, viscosity;

        private Kind(String name, Fluid fluid, int luminosity, int density, int temperature, int viscosity) {
            this.name = name;
            this.fluid = fluid;
            this.luminosity = luminosity;
            this.density = density;
            this.temperature = temperature;
            this.viscosity = viscosity;
            KINDS.put(name, this);
        }

        public String getName() { return this.name; }
        public String getUnlocalizedName() { return "fluid." + this.name; }
        public String getLocalizedName(Object stack) { return this.getBlock().getName().getString(); }
        public Block getBlock() { return this.fluid.defaultFluidState().createLegacyBlock().getBlock(); }
        public boolean canBePlacedInWorld() { return true; }
        public int getLuminosity() { return this.luminosity; }
        public int getDensity() { return this.density; }
        public int getTemperature() { return this.temperature; }
        public int getViscosity() { return this.viscosity; }
        public boolean isGaseous() { return this.density < 0; }
        public int getColor() { return -1; }
        /** 今の液体 */
        public Fluid vanilla() { return this.fluid; }
    }

    /** FluidStack */
    public static final class Stack {
        public int amount;
        private final Kind fluid;

        public Stack(Kind fluid, int amount) {
            this.fluid = Objects.requireNonNull(fluid);
            this.amount = amount;
        }

        public Kind getFluid() { return this.fluid; }
        public Stack copy() { return new Stack(this.fluid, this.amount); }
        public String getLocalizedName() { return this.fluid.getLocalizedName(this); }
        public String getUnlocalizedName() { return this.fluid.getUnlocalizedName(); }
        public boolean isFluidEqual(Stack other) { return other != null && this.fluid == other.fluid; }
        public boolean containsFluid(Stack other) { return this.isFluidEqual(other) && this.amount >= other.amount; }
    }

    /** 名前か今の id。無ければ null */
    public static Kind getFluid(String name) {
        Kind known = KINDS.get(name);
        ResourceLocation id = known != null || name == null ? null : ResourceLocation.tryParse(name);
        if (id != null && BuiltInRegistries.FLUID.containsKey(id)) {
            Fluid fluid = BuiltInRegistries.FLUID.get(id);
            return new Kind(name, fluid, fluid.defaultFluidState().createLegacyBlock().getLightEmission(), 1000, 300, 1000);
        }
        return known;
    }

    public static boolean isFluidRegistered(Object fluid) { return fluid instanceof Kind || fluid instanceof String name && getFluid(name) != null; }
    public static Stack getFluidStack(String name, int amount) { return isFluidRegistered(name) ? new Stack(getFluid(name), amount) : null; }
    public static String getFluidName(Object fluid) { return fluid instanceof Stack stack ? stack.fluid.name : fluid instanceof Kind kind ? kind.name : null; }
    public static Map<String, Kind> getRegisteredFluids() { return Map.copyOf(KINDS); }
    public static Kind lookupFluidForBlock(Block block) {
        return block instanceof LiquidBlock ? KINDS.values().stream().filter(kind -> kind.getBlock() == block).findFirst().orElse(null) : null;
    }

    /** 中身の入ったバケツ */
    public static ItemStack getFilledBucket(Stack stack) { return new ItemStack(stack.fluid.fluid.getBucket()); }
}
