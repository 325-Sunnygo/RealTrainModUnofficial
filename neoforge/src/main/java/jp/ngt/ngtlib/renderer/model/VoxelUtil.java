package jp.ngt.ngtlib.renderer.model;

import com.portofino.realtrainmodunofficial.client.model.NgtoShapes;
import jp.ngt.ngtlib.NGTCore;
import jp.ngt.ngtlib.block.BlockSet;
import jp.ngt.ngtlib.block.NGTObject;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.io.NGTText;
import jp.ngt.ngtlib.renderer.GLHelper;
import net.minecraft.world.level.block.Blocks;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** ブロックの塊とポリゴンの変換 (1.12.2) */
public final class VoxelUtil {
    private static final String MATERIAL = "mat1";

    private VoxelUtil() {
    }

    /** OBJ・MTL・PNG を書く */
    public static void exportToPolygon(NGTObject ngto, File file) {
        String base = file.getName().substring(0, file.getName().length() - "obj".length());
        File folder = file.getAbsoluteFile().getParentFile();
        NGTText.writeToText(file, obj(Shapes.of(ngto), base + "mtl"));
        NGTText.writeToText(new File(folder, base + "mtl"), mtl(base + "png"));
        int width = GLHelper.getBlockTextureWidth(), height = GLHelper.getBlockTextureHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, width, height, GLHelper.getBlockTexture(width, height).array(), 0, width);
        try {
            ImageIO.write(image, "png", new File(folder, base + "png"));
        } catch (IOException e) {
            NGTLog.debug("[VoxelUtil] %s", e);
        }
    }

    /** 描画の側 */
    private static final class Shapes {
        static PolygonModel of(NGTObject ngto) {
            return NgtoShapes.model(ngto, false);
        }
    }

    public static NGTObject importFromPolygon(File file, float scale) {
        return toVoxel(ModelLoader.loadModel(file, VecAccuracy.MEDIUM), scale);
    }

    private static String obj(PolygonModel model, String mtl) {
        Map<Vertex, Integer> vertices = new LinkedHashMap<>();
        Map<List<Float>, Integer> uvs = new LinkedHashMap<>();
        StringBuilder faces = new StringBuilder();
        for (GroupObject group : model.groupObjects) {
            for (Face face : group.faces) {
                faces.append('f');
                for (int i = 0; i < face.vertices.length; i++) {
                    TextureCoordinate uv = face.textureCoordinates[i];
                    faces.append(' ').append(number(vertices, face.vertices[i])).append('/').append(number(uvs, List.of(uv.getU(), uv.getV())));
                }
                faces.append('\n');
            }
        }
        StringBuilder out = new StringBuilder("#NGTLib v" + NGTCore.VERSION + " Obj File\nmtllib " + mtl + "\no default\nusemtl " + MATERIAL + "\n");
        vertices.keySet().forEach(v -> out.append("v ").append(v.getX()).append(' ').append(v.getY()).append(' ').append(v.getZ()).append('\n'));
        uvs.keySet().forEach(uv -> out.append("vt ").append(uv.get(0)).append(' ').append(uv.get(1)).append('\n'));
        return out.append(faces).toString();
    }

    /** OBJ の番号は 1 から */
    private static <T> int number(Map<T, Integer> known, T key) {
        return known.computeIfAbsent(key, k -> known.size() + 1);
    }

    private static String mtl(String texture) {
        return "#NGTLib v" + NGTCore.VERSION + " Mtl File\nnewmtl " + MATERIAL + "\nNs 7.843137\nKa 0.000000 0.000000 0.000000\n"
            + "Kd 0.800000 0.800000 0.800000\nKs 0.000000 0.000000 0.000000\nNi 1.000000\nd 0.000000\nillum 2\nmap_Kd " + texture + "\nmap_d " + texture + "\n";
    }

    /** 面が通る所を石にする */
    public static NGTObject toVoxel(PolygonModel model, float scale) {
        float[] box = model.getSize();
        int[] size = new int[3];
        for (int i = 0; i < 3; i++) {
            size[i] = Math.max(1, (int) Math.floor((box[i + 3] - box[i]) / scale));
        }
        boolean[][][] filled = new boolean[size[0]][size[1]][size[2]];
        for (GroupObject group : model.groupObjects) {
            for (Face face : group.faces) {
                for (int i = 0; i + 2 < face.vertices.length; i += 3) {
                    fill(filled, box, scale, face.vertices[i], face.vertices[i + 1], face.vertices[i + 2]);
                }
            }
        }
        List<BlockSet> blocks = new ArrayList<>(Collections.nCopies(size[0] * size[1] * size[2], BlockSet.AIR));
        NGTObject ngto = NGTObject.createNGTO(blocks, size[0], size[1], size[2], 0, 0, 0);
        for (int x = 0; x < size[0]; x++) {
            for (int y = 0; y < size[1]; y++) {
                for (int z = 0; z < size[2]; z++) {
                    if (filled[x][y][z]) {
                        ngto.setBlockSet(x, y, z, Blocks.STONE, 0);
                    }
                }
            }
        }
        return ngto;
    }

    private static void fill(boolean[][][] filled, float[] box, float scale, Vertex v1, Vertex v2, Vertex v3) {
        double abX = (v2.getX() - v1.getX()) / scale, abY = (v2.getY() - v1.getY()) / scale, abZ = (v2.getZ() - v1.getZ()) / scale;
        double bcX = (v3.getX() - v2.getX()) / scale, bcY = (v3.getY() - v2.getY()) / scale, bcZ = (v3.getZ() - v2.getZ()) / scale;
        double length = Math.sqrt(Math.max(abX * abX + abY * abY + abZ * abZ, bcX * bcX + bcY * bcY + bcZ * bcZ));
        int steps = Math.max(1, (int) Math.floor(length * 2.0D));
        for (int i = 0; i <= steps; i++) {
            double a = (double) i / steps;
            for (int j = 0; j <= i; j++) {
                double b = (double) j / steps;
                int x = (int) Math.floor((v1.getX() - box[0]) / scale + abX * a + bcX * b);
                int y = (int) Math.floor((v1.getY() - box[1]) / scale + abY * a + bcY * b);
                int z = (int) Math.floor((v1.getZ() - box[2]) / scale + abZ * a + bcZ * b);
                if (x >= 0 && x < filled.length && y >= 0 && y < filled[0].length && z >= 0 && z < filled[0][0].length) {
                    filled[x][y][z] = true;
                }
            }
        }
    }
}
