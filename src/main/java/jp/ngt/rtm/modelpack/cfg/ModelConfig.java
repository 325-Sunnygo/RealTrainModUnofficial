package jp.ngt.rtm.modelpack.cfg;


public abstract class ModelConfig extends ResourceConfig {
    /** texture path */
    public String buttonTexture;

    /** ngtodedicated */
    public float scale;
    public float[] offset;

    /** */
    public boolean smoothing;
    /** display (Obj, Mqo ON ) */
    public boolean doCulling;
    /** polygon "LOW":+-16.000 range only rendering "MEDIUM": */
    public String accuracy;

    public String serverScriptPath;

    public String guiScriptPath;
    public String guiTexture;

    public float[] renderAABB;
    /** (1.12.2) */
    public String[] collisionParts;
    public String vertexShaderPath;
    public String fragmentShaderPath;

    public String customIconTexture;

    /** Config initialization */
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

    /** ModelSet */
    public abstract String getModelType();

    public static class Parts {
        /** object name */
        public String[] objects;
        /** coordinates */
        public float[] pos;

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
        /** modelfile path( ) */
        public String modelFile;

        /** material support texturefile path {material , texturepath, ("L… */
        public String[][] textures;

        public String rendererPath;
    }
}