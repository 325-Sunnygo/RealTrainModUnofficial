package jp.ngt.rtm.modelpack.cfg;

/** モデルの JSON */
public abstract class ModelConfig extends ResourceConfig {
    public String buttonTexture;

    public float scale;
    public float[] offset;

    public boolean smoothing;
    public boolean doCulling;
    public String accuracy;

    public String serverScriptPath;

    public String guiScriptPath;
    public String guiTexture;

    public float[] renderAABB;
    public String[] collisionParts;

    public String customIconTexture;

    public void init() {
        super.init();

        if (this.tags == null) {
            this.tags = "";
        }

        if (this.scale <= 0.0F) {
            this.scale = 1.0F;
        }

        if (this.offset == null || this.offset.length != 3) {
            this.offset = new float[3];
        }

        if (this.renderAABB == null || this.renderAABB.length != 6) {
            this.renderAABB = new float[]{0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F};
        }
    }

    public abstract String getModelType();

    /** 描くモデル。無ければ null */
    public ModelSource getModel() { return null; }

    static ModelSource single(String file, String texture) {
        ModelSource source = new ModelSource();
        source.modelFile = file;
        source.textures = new String[][]{{"default", texture}};
        return source;
    }

    public static class Parts {
        public String[] objects;
        public float[] pos;

        public Parts() {
        }

        /** 1.12.2 は内側のクラスなので、外側を渡して作る */
        public Parts(ModelConfig outer) {
        }

        public void initParts() {
            if (this.objects == null) {
                this.objects = new String[0];
            }

            if (this.pos == null || this.pos.length != 3) {
                this.pos = new float[3];
            }
        }
    }

    public static class ModelSource {
        public String modelFile;

        public String[][] textures;

        public String rendererPath;

        /** 1.12.2: 両方あれば、このシェーダーで描く */
        public String vertexShaderPath;
        public String fragmentShaderPath;

        /** {頂点, 画素}。片方でも無ければ null */
        public String[] shaders() {
            return this.vertexShaderPath == null || this.fragmentShaderPath == null ? null : new String[]{this.vertexShaderPath, this.fragmentShaderPath};
        }

        public ModelSource() {
        }

        public ModelSource(ModelConfig outer) {
        }
    }
}
