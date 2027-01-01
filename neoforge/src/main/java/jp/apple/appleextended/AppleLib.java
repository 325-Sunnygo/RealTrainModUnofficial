package jp.apple.appleextended;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** AppleExtended の名前と版。scripts の判定用 */
public final class AppleLib {
    public static final String MODID = "appleextended";
    public static final String NAME = "AppleExtended";
    /** 合わせている本家の版 */
    public static final String VERSION = "2.5.5";
    public static final Logger LOGGER = LogManager.getLogger(NAME);

    private AppleLib() {
    }

    /** 登録した物 */
    public static final class RegistryEvents {
        private RegistryEvents() {
        }

        public static TrainModelBlock getBLOCK_TRAIN_MODEL() {
            return AppleExtended.TRAIN_MODEL.get();
        }

        public static net.minecraft.world.item.Item getITEM_TRAIN_MODEL() {
            return AppleExtended.TRAIN_MODEL_ITEM.get();
        }
    }

    /** 旧 ARSEBlocks */
    public static final class ArseBlocks {
        private ArseBlocks() {
        }

        public static SounderBlock getSounder() {
            return AppleExtended.SOUNDER.get();
        }

        public static SoundRemoverBlock getSoundRemover() {
            return AppleExtended.SOUND_REMOVER.get();
        }
    }

    /** 旧 ARSE */
    public static final class Arse {
        public static final String MODID = "arse";
        public static final String NAME = "ARSE";
        public static final String VERSION = "1.0.0";

        private Arse() {
        }
    }

    /** 旧 ARTPECore */
    public static final class Artpe {
        public static final String MODID = "artpe";
        public static final String NAME = "ARTPE";
        public static final String VERSION = "1.0";

        private Artpe() {
        }

        public static TrainPlacerBlock getTrainPlacerBlock() {
            return AppleExtended.TRAIN_PLACER.get();
        }

        public static FormationItem getItemArtpeTrain() {
            return AppleExtended.FORMATION_ITEM.get();
        }
    }
}
