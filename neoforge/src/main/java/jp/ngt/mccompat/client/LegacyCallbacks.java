package jp.ngt.mccompat.client;

/** スクリプトが作って渡す画面側の部品 */
public final class LegacyCallbacks {
    private LegacyCallbacks() {
    }

    /** IItemColor */
    public interface ItemTint {
        int func_186726_a(Object stack, int tint);
    }

    /** IBlockColor */
    public interface BlockTint {
        int func_186720_a(Object state, Object world, Object pos, int tint);
    }

    /** IResourceManagerReloadListener */
    public interface Reload {
        void func_110549_a(Object resources);
    }

    /** IParticleFactory */
    public interface ParticleMaker {
        Object func_178902_a(int id, Object world, double x, double y, double z, double vx, double vy, double vz, int... data);
    }

    /** ItemMeshDefinition */
    public interface MeshDefinition {
        Object func_178113_a(Object stack);
    }

    /** GuiYesNoCallback */
    public interface YesNo {
        void func_73878_a(boolean yes, int id);
    }

    /** SkinManager.SkinAvailableCallback */
    public interface SkinReady {
        void func_180521_a(Object kind, Object texture, Object skin);
    }

    /** IMultipassModel */
    public interface Multipass {
        void func_187054_b(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale);
    }
}
