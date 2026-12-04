package com.portofino.realtrainmodunofficial.script;

import jp.ngt.ngtlib.io.NGTFileLoader;

import java.util.HashSet;
import java.util.Set;

/** script commonfrontprocessing (client/server for) */
public final class PackScriptSource {

    /** Nashorn executefront evaluate common */
    /** GL model renderingscript (TrainScriptSyste… */
    public static final String PRELUDE_GL =
            // GL11/GL12/BufferUtils/OpenGlHelper rendering Ja…
            bindOpt("GL11", "jp.ngt.ngtlib.renderer.GL11Facade")
            + "var GL12 = GL11;\n"
            + bindOpt("GL13", "jp.ngt.ngtlib.renderer.GL13Facade")
            + bindOpt("GL14", "jp.ngt.ngtlib.renderer.GL14Facade")
            // LWJGL2 BufferUtils / 1.12 OpenGlHelper (NGTO…
            + bindOpt("BufferUtils", "jp.ngt.ngtlib.renderer.BufferUtilsCompat")
            + bindOpt("OpenGlHelper", "jp.ngt.ngtlib.renderer.OpenGlHelperCompat")
            // Parts rendering jp.ngt.rtm.render.Parts GLRe…
            + bindOpt("Parts", "jp.ngt.rtm.render.Parts")
            + bindOpt("ActionParts", "jp.ngt.rtm.render.ActionParts");

    public static final String PRELUDE_NO_GL =
            // rtm-ts Multi-target
            "var RTMX_COMPAT_TARGETS = (typeof RTMX_COMPAT_TARGETS !== 'undefined' && RTMX_COMPAT_TARGETS) ? RTMX_COMPAT_TARGETS : {};\n" +
            // ★ all bindOpt (safe )
            bindOpt("MathHelper", "jp.ngt.mccompat.MathHelper")
            // importPackage(net.minecraft.util) ResourceLo…
            + bindOpt("ResourceLocation", "jp.ngt.mccompat.ResourceLocation")
            // LWJGL2 input (SRB3/NGTO Builder)
            + bindOpt("Keyboard", "jp.ngt.mccompat.input.Keyboard")
            + bindOpt("Mouse", "jp.ngt.mccompat.input.Mouse")
            // 1.7.10 net.minecraft.init.Blocks
            + bindOpt("Blocks", "jp.ngt.mccompat.init.Blocks")
            // 1.7.10 blockclass → 1.21 class (instanceof for)
            + bindOpt("BlockStairs", net.minecraft.world.level.block.StairBlock.class)
            + bindOpt("BlockDoor", net.minecraft.world.level.block.DoorBlock.class)
            + bindOpt("BlockFenceGate", net.minecraft.world.level.block.FenceGateBlock.class)
            + bindOpt("BlockLog", net.minecraft.world.level.block.RotatedPillarBlock.class)
            + "var BlockOldLog = BlockLog;\n"
            + "var BlockNewLog = BlockLog;\n"
            + bindOpt("BlockLadder", net.minecraft.world.level.block.LadderBlock.class)
            + bindOpt("BlockButton", net.minecraft.world.level.block.ButtonBlock.class)
            + bindOpt("BlockSlab", net.minecraft.world.level.block.SlabBlock.class)
            + bindOpt("Block", net.minecraft.world.level.block.Block.class)
            + bindOpt("ITileEntityProvider", net.minecraft.world.level.block.EntityBlock.class)
            // 1.7.10 TextureMap (block )
            + bindOpt("TextureMap", "jp.ngt.mccompat.TextureMap")
            + bindOpt("ItemBlock", net.minecraft.world.item.BlockItem.class)
            // 1.7.10 NBT
            + bindOpt("NBTTagCompound", "jp.ngt.mccompat.nbt.NBTTagCompound")
            + bindOpt("NBTTagList", "jp.ngt.mccompat.nbt.NBTTagList")
            // jp.ngt — importPackage delay execute "is…
            + bindOpt("RTMCore", "jp.ngt.rtm.RTMCore") +
            bindOpt("RTMItem", "jp.ngt.rtm.RTMItem") +
            bindOpt("RTMBlock", "jp.ngt.rtm.RTMBlock") +
            bindOpt("RTMRail", "jp.ngt.rtm.RTMRail") +
            bindOpt("ItemRail", "jp.ngt.rtm.item.ItemRail") +
            bindOpt("RailPosition", "jp.ngt.rtm.rail.util.RailPosition") +
            bindOpt("RailMapBasic", "jp.ngt.rtm.rail.util.RailMapBasic") +
            bindOpt("RailMaker", "jp.ngt.rtm.rail.util.RailMaker") +
            bindOpt("RailDir", "jp.ngt.rtm.rail.util.RailDir") +
            bindOpt("TileEntityLargeRailBase", "jp.ngt.rtm.rail.TileEntityLargeRailBase") +
            bindOpt("TileEntityLargeRailCore", "jp.ngt.rtm.rail.TileEntityLargeRailCore") +
            bindOpt("NGTLog", "jp.ngt.ngtlib.io.NGTLog") +
            // SL / (importPackage no-op directly …
            bindOpt("EnumParticleTypes", "jp.ngt.mccompat.EnumParticleTypes") +
            bindOpt("PerlinNoise", "jp.ngt.ngtlib.math.PerlinNoise") +
            bindOpt("ColorUtil", "jp.ngt.ngtlib.util.ColorUtil") +
            bindOpt("__rtmuScaffold", "jp.ngt.rtm.block.tileentity.TileEntityScaffold") +
            "var TileEntityScaffold = __rtmuScaffold === null ? null : __rtmuScaffold.TYPE;\n" +
            bindOpt("NGTMath", "jp.ngt.ngtlib.math.NGTMath") +
            bindOpt("Vec3", "jp.ngt.ngtlib.math.Vec3") +
            // Legacy behavior.
            bindOpt("Axis", "jp.ngt.ngtlib.math.Axis") +
            bindOpt("NGTUtil", "jp.ngt.ngtlib.util.NGTUtil") +
            bindOpt("NGTUtilClient", "jp.ngt.ngtlib.util.NGTUtilClient") +
            bindOpt("MCWrapper", "jp.ngt.ngtlib.util.MCWrapper") +
            bindOpt("MCWrapperClient", "jp.ngt.ngtlib.util.MCWrapperClient") +
            bindOpt("BlockUtil", "jp.ngt.ngtlib.block.BlockUtil") +
            bindOpt("TileEntityCustom", "jp.ngt.ngtlib.block.TileEntityCustom") +
            bindOpt("NGTObject", "jp.ngt.ngtlib.block.NGTObject") +
            bindOpt("BlockSet", "jp.ngt.ngtlib.block.BlockSet") +
            bindOpt("GLHelper", "jp.ngt.ngtlib.renderer.GLHelper") +
            bindOpt("NGTRenderer", "jp.ngt.ngtlib.renderer.NGTRenderer") +
            bindOpt("NGTRenderHelper", "jp.ngt.ngtlib.renderer.NGTRenderHelper") +
            bindOpt("NGTObjectRenderer", "jp.ngt.ngtlib.renderer.NGTObjectRenderer") +
            bindOpt("MCTE", "jp.ngt.mcte.MCTE") +
            bindOpt("ItemMiniature", "jp.ngt.mcte.item.ItemMiniature") +
            // vehicle/railrenderingscript directly new renderingclass
            bindOpt("ActionType", "jp.ngt.rtm.render.ActionType") +
            bindOpt("ModelObject", "jp.ngt.rtm.render.ModelObject") +
            bindOpt("PartsRenderer", "jp.ngt.rtm.render.PartsRenderer") +
            bindOpt("VehiclePartsRenderer", "jp.ngt.rtm.render.VehiclePartsRenderer") +
            bindOpt("RailPartsRenderer", "jp.ngt.rtm.render.RailPartsRenderer") +
            bindOpt("MachinePartsRenderer", "jp.ngt.rtm.render.MachinePartsRenderer") +
            bindOpt("SignalPartsRenderer", "jp.ngt.rtm.render.SignalPartsRenderer") +
            bindOpt("WirePartsRenderer", "jp.ngt.rtm.render.WirePartsRenderer") +
            bindOpt("OrnamentPartsRenderer", "jp.ngt.rtm.render.OrnamentPartsRenderer") +
            bindOpt("TileEntityPartsRenderer", "jp.ngt.rtm.render.TileEntityPartsRenderer") +
            bindOpt("EntityPartsRenderer", "jp.ngt.rtm.render.EntityPartsRenderer") +
            bindOpt("RenderPass", "jp.ngt.rtm.render.RenderPass") +
            // state set (script )
            bindOpt("ResourceState", "jp.ngt.rtm.modelpack.state.ResourceState") +
            bindOpt("DataMap", "jp.ngt.rtm.modelpack.state.DataMap") +
            bindOpt("TrainState", "jp.ngt.rtm.entity.train.util.TrainState") +
            bindOpt("TrainConfig", "jp.ngt.rtm.modelpack.cfg.TrainConfig") +
            bindOpt("ModelPackManager", "jp.ngt.rtm.modelpack.ModelPackManager") +
            bindOpt("Formation", "jp.ngt.rtm.entity.train.util.Formation") +
            bindOpt("EnumNotch", "jp.ngt.rtm.entity.train.util.EnumNotch") +
            // rail
            bindOpt("Point", "jp.ngt.rtm.rail.util.Point") +
            bindOpt("RailMap", "jp.ngt.rtm.rail.util.RailMap") +
            bindOpt("RailProperty", "jp.ngt.rtm.rail.util.RailProperty") +
            bindOpt("SwitchType", "jp.ngt.rtm.rail.util.SwitchType") +
            bindOpt("MarkerState", "jp.ngt.rtm.rail.util.MarkerState") +
            bindOpt("TileEntityLargeRailSwitchCore", "jp.ngt.rtm.rail.TileEntityLargeRailSwitchCore") +
            bindOpt("TileEntityMarker", "jp.ngt.rtm.rail.TileEntityMarker") +
            // model (vertex script for)
            bindOpt("NGTTessellator", "jp.ngt.ngtlib.renderer.NGTTessellator") +
            bindOpt("ModelLoader", "jp.ngt.ngtlib.renderer.model.ModelLoader") +
            bindOpt("VecAccuracy", "jp.ngt.ngtlib.renderer.model.VecAccuracy") +
            bindOpt("GroupObject", "jp.ngt.ngtlib.renderer.model.GroupObject") +
            bindOpt("Face", "jp.ngt.ngtlib.renderer.model.Face") +
            bindOpt("Vertex", "jp.ngt.ngtlib.renderer.model.Vertex") +
            bindOpt("TextureCoordinate", "jp.ngt.ngtlib.renderer.model.TextureCoordinate") +
            bindOpt("TextureSet", "jp.ngt.ngtlib.renderer.model.TextureSet") +
            bindOpt("Material", "jp.ngt.ngtlib.renderer.model.Material") +
            bindOpt("PolygonModel", "jp.ngt.ngtlib.renderer.model.PolygonModel") +
            // IO world
            bindOpt("NGTText", "jp.ngt.ngtlib.io.NGTText") +
            bindOpt("NGTFileLoader", "jp.ngt.ngtlib.io.NGTFileLoader") +
            bindOpt("ScriptUtil", "jp.ngt.ngtlib.io.ScriptUtil") +
            bindOpt("NGTWorld", "jp.ngt.ngtlib.world.NGTWorld") +
            bindOpt("TileEntityPlaceable", "jp.ngt.ngtlib.block.TileEntityPlaceable") +
            // Comment translated.
            bindOpt("Connection", "jp.ngt.rtm.electric.Connection") +
            bindOpt("WireManager", "jp.ngt.rtm.electric.WireManager") +
            bindOpt("SignalLevel", "jp.ngt.rtm.electric.SignalLevel") +
            bindOpt("BlockInsulator", "jp.ngt.rtm.electric.BlockInsulator") +
            bindOpt("TileEntityInsulator", "jp.ngt.rtm.electric.TileEntityInsulator") +
            bindOpt("TileEntityConnectorBase", "jp.ngt.rtm.electric.TileEntityConnectorBase") +
            // entity item
            bindOpt("EntityVehicleBase", "jp.ngt.rtm.entity.vehicle.EntityVehicleBase") +
            bindOpt("EntityTrainBase", "jp.ngt.rtm.entity.train.EntityTrainBase") +
            bindOpt("EntityBogie", "jp.ngt.rtm.entity.train.EntityBogie") +
            bindOpt("SoundUpdaterTrain", "jp.ngt.rtm.sound.SoundUpdaterTrain") +
            bindOpt("ItemInstalledObject", "jp.ngt.rtm.item.ItemInstalledObject") +
            bindOpt("RTMResource", "jp.ngt.rtm.RTMResource") +
            bindOpt("EntityVehiclePart", "jp.ngt.rtm.entity.train.parts.EntityVehiclePart") +
            // 1.7.10 class (script instanceof )
            bindOpt("Entity", net.minecraft.world.entity.Entity.class) +
            bindOpt("EntityPlayer", net.minecraft.world.entity.player.Player.class) +
            bindOpt("EntityLivingBase", net.minecraft.world.entity.LivingEntity.class) +
            bindOpt("World", net.minecraft.world.level.Level.class) +
            bindOpt("ItemStack", net.minecraft.world.item.ItemStack.class) +
            bindOpt("Item", net.minecraft.world.item.Item.class) +
            bindOpt("TileEntity", net.minecraft.world.level.block.entity.BlockEntity.class) +
            // 1.12 Forge mod exists (rtm-ts mc1122 c…
            bindOpt("Loader", "net.minecraftforge.fml.common.Loader") +
            // importPackage(net.minecraft.client) reference Mine…
            bindOpt("Minecraft", "jp.ngt.mccompat.Minecraft");

    /** GL (rendering GLRecorder for) */
    /** ★ES6 function (Object.assign / Array.from )… */
    /** class safe Java.type */
    private static final String BIND_HELPER =
        "var __rtmOrigPackages = typeof Packages !== 'undefined' ? Packages : null;\n"
        + "var __rtmOrigImportPackage = typeof importPackage === 'function' ? importPackage : null;\n"
        + "function __rtmBind(fqn) { try { return Java.type(fqn); } catch (e) { return null; } }\n"
        // ★GraalJS Nashorn delay importPackage
        // LegacyPackageIndex (RTMU innerclass )
        + "function __rtmImportPackage(name) {\n"
        + "  var classes = __rtmClassesOf.classesOf(name);\n"
        + "  if (classes && classes.length > 0) {\n"
        + "    for (var i = 0; i < classes.length; i++) {\n"
        + "      var fqn = classes[i];\n"
        + "      var simple = fqn.substring(fqn.lastIndexOf('.') + 1);\n"
        + "      try { this[simple] = Java.type(fqn); } catch (e) {}\n"
        + "    }\n"
        + "    return true;\n"
        + "  }\n"
        + "  return false;\n"
        + "}\n"
        + "function importPackage(pkg) {\n"
        + "  var name = typeof pkg === 'string' ? pkg : String(pkg).replace(/^\\[JavaPackage /,'').replace(/\\]$/,'');\n"
        + "  if (!__rtmImportPackage(name) && __rtmOrigImportPackage && __rtmOrigPackages) {\n"
        + "    try {\n"
        + "      var parts = name.split('.');\n"
        + "      var target = __rtmOrigPackages;\n"
        + "      for (var i = 0; i < parts.length && target; i++) { target = target[parts[i]]; }\n"
        + "      if (target) { __rtmOrigImportPackage(target); }\n"
        + "    } catch (e) {}\n"
        + "  }\n"
        + "}\n"
        + "function importClass(cls) {\n"
        + "  try { this[String(cls).replace(/^class /,'').replace(/^\\[JavaClass /,'').replace(/\\]$/,'').split('.').pop()] = cls; } catch (e) { this[String(cls).split('.').pop()] = cls; }\n"
        + "}\n";

    /** KaizPatchX script 1.7.10 Packages.xxx directlyreference */
    private static final String PACKAGE_SHIM = """
var __rtmClassMap = {
  'org.lwjgl.opengl.GL11': 'jp.ngt.ngtlib.renderer.GL11Facade',
  'org.lwjgl.opengl.GL12': 'jp.ngt.ngtlib.renderer.GL11Facade',
  'org.lwjgl.opengl.GL13': 'jp.ngt.ngtlib.renderer.GL13Facade',
  'org.lwjgl.opengl.GL14': 'jp.ngt.ngtlib.renderer.GL14Facade',
  'org.lwjgl.BufferUtils': 'jp.ngt.ngtlib.renderer.BufferUtilsCompat',
  'org.lwjgl.input.Keyboard': 'jp.ngt.mccompat.input.Keyboard',
  'org.lwjgl.input.Mouse': 'jp.ngt.mccompat.input.Mouse',
  'net.minecraft.util.ResourceLocation': 'jp.ngt.mccompat.ResourceLocation',
  'net.minecraft.util.MathHelper': 'jp.ngt.mccompat.MathHelper',
  'net.minecraft.util.math.MathHelper': 'jp.ngt.mccompat.MathHelper',
  'net.minecraft.util.Vec3': 'jp.ngt.ngtlib.math.Vec3',
  'net.minecraft.util.ChunkCoordinates': 'jp.ngt.mccompat.ChunkCoordinates',
  'net.minecraft.util.AxisAlignedBB': 'jp.ngt.mccompat.AxisAlignedBB',
  'net.minecraft.util.EnumParticleTypes': 'jp.ngt.mccompat.EnumParticleTypes',
  'net.minecraft.world.EnumSkyBlock': 'jp.ngt.mccompat.EnumSkyBlock',
  'net.minecraft.world.World': 'net.minecraft.world.level.Level',
  'net.minecraft.world.biome.BiomeGenBase': 'jp.ngt.mccompat.BiomeGenBase',
  'net.minecraft.world.gen.structure.MapGenStructureData': 'jp.ngt.mccompat.world.MapGenStructureData',
  'net.minecraft.entity.Entity': 'net.minecraft.world.entity.Entity',
  'net.minecraft.entity.EntityLivingBase': 'net.minecraft.world.entity.LivingEntity',
  'net.minecraft.entity.player.EntityPlayer': 'net.minecraft.world.entity.player.Player',
  'net.minecraft.entity.player.EntityPlayerMP': 'jp.ngt.mccompat.PlayerCompat',
  'net.minecraft.tileentity.TileEntity': 'net.minecraft.world.level.block.entity.BlockEntity',
  'net.minecraft.nbt.NBTTagCompound': 'jp.ngt.mccompat.nbt.NBTTagCompound',
  'net.minecraft.nbt.NBTTagList': 'jp.ngt.mccompat.nbt.NBTTagList',
  'net.minecraft.math.BlockPos': 'net.minecraft.core.BlockPos',
  'net.minecraft.util.math.BlockPos': 'net.minecraft.core.BlockPos',
  'net.minecraft.client.Minecraft': 'jp.ngt.mccompat.Minecraft',
  'net.minecraft.client.gui.Gui': 'jp.ngt.mccompat.Gui',
  'net.minecraft.client.renderer.texture.TextureMap': 'jp.ngt.mccompat.TextureMap',
  'net.minecraft.client.renderer.texture.TextureUtil': 'jp.ngt.mccompat.TextureUtil',
  'net.minecraft.client.renderer.texture.DynamicTexture': 'jp.ngt.mccompat.DynamicTexture',
  'net.minecraft.client.renderer.OpenGlHelper': 'jp.ngt.ngtlib.renderer.OpenGlHelperCompat',
  'net.minecraftforge.client.model.ModelFormatException': 'jp.ngt.ngtlib.renderer.model.ModelFormatException',
  'net.minecraft.network.play.server.S21PacketChunkData': 'jp.ngt.mccompat.network.PacketChunkDataCompat',
  'net.minecraft.init.Blocks': 'jp.ngt.mccompat.init.Blocks',
  'net.minecraft.block.Block': 'net.minecraft.world.level.block.Block',
  'net.minecraft.block.BlockStairs': 'net.minecraft.world.level.block.StairBlock',
  'net.minecraft.block.BlockDoor': 'net.minecraft.world.level.block.DoorBlock',
  'net.minecraft.block.BlockFenceGate': 'net.minecraft.world.level.block.FenceGateBlock',
  'net.minecraft.block.BlockLog': 'net.minecraft.world.level.block.RotatedPillarBlock',
  'net.minecraft.block.BlockOldLog': 'net.minecraft.world.level.block.RotatedPillarBlock',
  'net.minecraft.block.BlockNewLog': 'net.minecraft.world.level.block.RotatedPillarBlock',
  'net.minecraft.block.BlockLadder': 'net.minecraft.world.level.block.LadderBlock',
  'net.minecraft.block.BlockButton': 'net.minecraft.world.level.block.ButtonBlock',
  'net.minecraft.block.BlockSlab': 'net.minecraft.world.level.block.SlabBlock',
  'net.minecraft.block.ITileEntityProvider': 'net.minecraft.world.level.block.EntityBlock',
  'cpw.mods.fml.common.Loader': 'jp.ngt.mccompat.FmlLoader'
};
// Java.type('org.lwjgl.opengl.GL11') directlyreference compatibilityclass
// (KaizPatchX 1.7.10 class 1.21 required)
var __rtmRealJavaType = Java.type;
Java.type = function(fqn) {
  var mapped = __rtmClassMap[fqn];
  return __rtmRealJavaType(mapped || fqn);
};
function __rtmResolveClass(fqn) {
  var mapped = __rtmClassMap[fqn];
  if (mapped) {
    try { return Java.type(mapped); } catch (e) { return null; }
  }
  try { return Java.type(fqn); } catch (e) { return null; }
}
function __rtmPackageNode(prefix) {
  var node = {};
  node.toString = function() { return '[JavaPackage ' + (prefix || '') + ']'; };
  node.__noSuchProperty__ = function(name) {
    var fqn = prefix ? (prefix + '.' + name) : name;
    var cls = __rtmResolveClass(fqn);
    if (cls !== null) { return cls; }
    return __rtmPackageNode(fqn);
  };
  return node;
}
Packages = __rtmPackageNode('');
""";

    public static final String PRELUDE = BIND_HELPER + PACKAGE_SHIM + PRELUDE_GL + PRELUDE_NO_GL;
    /** Server scripts do not initialize optional client… */
    public static final String SERVER_PRELUDE = PRELUDE.replaceAll(
        "(?m)^var (NGTUtilClient|MCWrapperClient|Minecraft|SoundUpdaterTrain|PartsRenderer|VehiclePartsRenderer|RailPartsRenderer|MachinePartsRenderer|SignalPartsRenderer|WirePartsRenderer|OrnamentPartsRenderer|TileEntityPartsRenderer|EntityPartsRenderer|NGTObjectRenderer|NGTRenderer|NGTRenderHelper) = __rtmBind[^\\n]*\\n", "var $1 = null;\n");

    /** ★ class (class ) */
    private static String bindOpt(String name, Class<?> type) {
        return bindOpt(name, type.getName());
    }

    private static String bindOpt(String name, String fqn) {
        // failure class __bindFails (ScriptUtil.doScript …
        return "var " + name + " = __rtmBind('" + fqn + "'); "
                + "if (" + name + " === null) { "
                + "if (typeof __bindFails === 'undefined') { __bindFails = ''; } "
                + "__bindFails += '" + name + " '; }\n";
    }

    private PackScriptSource() {
    }

    /** include decompress return ( exclude) */
    public static String prepare(String source) {
        return prepare(source, null);
    }

    /** ModelPackManager.loadScript same //include decompress */
    public static String prepare(String source, String path) {
        return prepare(source, path, NGTFileLoader::findAsset);
    }

    /** Allows development tools to resolve includes with… */
    public static String prepare(String source, String path, java.util.function.Function<String, byte[]> loader) {
        // KaizPatchX same: script
        return resolveIncludes(source, new HashSet<>(), loader);
    }

    public static String resolveIncludes(String source, Set<String> visited) {
        return resolveIncludes(source, visited, NGTFileLoader::findAsset);
    }

    public static String resolveIncludes(String source, Set<String> visited,
                                         java.util.function.Function<String, byte[]> loader) {
        return LegacyScriptIncludes.expand(source, visited, path -> {
            byte[] bytes = loader.apply(path);
            if (bytes == null) {
                return null;
            }
            return decode(bytes);
        });
    }

    public static String decode(byte[] bytes) {
        String text = jp.ngt.ngtlib.io.NGTText.decodeText(bytes);
        return text.startsWith("\ufeff") ? text.substring(1) : text;
    }

}
