package jp.ngt.rtm.modelpack.cfg;

/** レールの JSON */
public class RailConfig extends ModelConfig {
    public static final String TYPE = "ModelRail";

    public String railName;
    public ModelSource model;

    public int ballastWidth;
    public boolean allowCrossing;
    public BallastSet[] defaultBallast;

    @Deprecated
    public String railModel;
    @Deprecated
    public String railTexture;

    @Override
    public void init() {
        super.init();

        if (this.model == null) {
            this.model = single(this.railModel, this.railTexture);
        }

        if (this.ballastWidth <= 0) {
            this.ballastWidth = 3;
        } else if ((this.ballastWidth & 1) == 0) {
            ++this.ballastWidth;
        }
    }

    @Override
    public String getName() {
        return this.railName;
    }

    @Override
    public ModelSource getModel() {
        return this.model;
    }

    @Override
    public String getModelType() {
        return TYPE;
    }

    public static RailConfig getDummy() {
        RailConfig cfg = new RailConfig();
        cfg.railName = "dummy";
        cfg.railModel = "1067mm_Wood";
        cfg.ballastWidth = 3; // 壊した時に取り残さない
        return cfg;
    }

    public static class BallastSet {
        public String blockName;
        public int blockMetadata;
        public float height;

        public BallastSet() {
        }

        public BallastSet(RailConfig outer) {
        }
    }
}
