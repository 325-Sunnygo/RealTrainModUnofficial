package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.rtm.modelpack.ModelPackManager;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import javax.script.ScriptEngine;

/** JSON・スクリプト・初期値の組 */
public abstract class ModelSetBase<T> extends ResourceSet<T> {
    protected final T cfg;
    private final boolean isDummyModel;

    public ScriptEngine serverSE;
    public String scriptLoadError;

    public ScriptEngine guiSE;
    public ResourceLocation guiTexture;

    protected ModelSetBase() {
        this.cfg = this.getDummyConfig();
        this.isDummyModel = true;
        this.dataFormatter = new jp.ngt.rtm.modelpack.state.DataFormatter(
                this.cfg instanceof jp.ngt.rtm.modelpack.cfg.ResourceConfig rc ? rc : null);
    }

    protected ModelSetBase(T config) {
        this.cfg = config;
        this.isDummyModel = false;
        this.dataFormatter = new jp.ngt.rtm.modelpack.state.DataFormatter(
                config instanceof jp.ngt.rtm.modelpack.cfg.ResourceConfig rc ? rc : null);

        if (config instanceof ModelConfig mcfg) {
            if (mcfg.serverScriptPath != null && !mcfg.serverScriptPath.isBlank()) {
                try {
                    String script = ModelPackManager.INSTANCE.getScript(mcfg.serverScriptPath);
                    if (script != null) {
                        this.serverSE = ScriptUtil.doServerScript(script, mcfg.serverScriptPath);
                    }
                } catch (Throwable t) {
                    this.scriptLoadError = "server:" + mcfg.serverScriptPath + ": " + t.getMessage();
                    com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.error(
                            "[RTMU] server script load failed ({} / {})",
                            mcfg.getName(), mcfg.serverScriptPath, t);
                }
            }

            if (FMLEnvironment.dist == Dist.CLIENT
                    && mcfg.guiScriptPath != null && !mcfg.guiScriptPath.isBlank()) {
                try {
                    String script = ModelPackManager.INSTANCE.getScript(mcfg.guiScriptPath);
                    if (script != null) {
                        this.guiSE = ScriptUtil.doScript(script, mcfg.guiScriptPath);
                    }
                } catch (Throwable t) {
                    this.scriptLoadError = "gui:" + mcfg.guiScriptPath + ": " + t.getMessage();
                    com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.error(
                            "[RTMU] gui script load failed ({} / {}): {}",
                            mcfg.getName(), mcfg.guiScriptPath, t.toString());
                }
                if (mcfg.guiTexture != null && !mcfg.guiTexture.isBlank()) {
                    this.guiTexture = ModelPackManager.INSTANCE.getResource(mcfg.guiTexture).toReal();
                }
            }
        }
    }

    public T getConfig() {
        return this.cfg;
    }

    /** モデルを引くための定義 */
    private Object definition;

    @SuppressWarnings("unchecked")
    public <S extends ModelSetBase<?>> S from(Object definition) {
        this.definition = definition;
        return (S) this;
    }

    public Object getDefinition() {
        return this.definition;
    }

    /** 描いているモデル。サーバーでは null */
    public jp.ngt.rtm.render.ModelObject getModelObject() {
        return FMLEnvironment.dist == Dist.CLIENT ? Client.body(this.definition) : null;
    }

    /** modelObj */
    public jp.ngt.rtm.render.ModelObject getModelObj() {
        return this.getModelObject();
    }

    /** model */
    public Object getModel() {
        return this.getModelObject();
    }

    /** buttonTexture */
    public Object getButtonTexture() {
        return this.cfg instanceof ModelConfig config && config.buttonTexture != null ? ModelPackManager.INSTANCE.getResource(config.buttonTexture) : null;
    }

    protected static jp.ngt.rtm.render.ModelObject[] bogies(ModelSetBase<?> set) {
        return Client.bogies(set.definition);
    }

    /** 選択ボタンと、乗せた時のモデル */
    public void renderSelectButton(Object button, Object minecraft, int mouseX, int mouseY) {
        Client.button(this, button, minecraft, mouseX, mouseY);
    }

    public void renderModelInGui(Object minecraft) {
        Client.gui(this);
    }

    /** サーバーで読まないように分ける */
    private static final class Client {
        static jp.ngt.rtm.render.ModelObject body(Object definition) {
            return com.portofino.realtrainmodunofficial.client.render.ModelSetModels.body(definition);
        }

        static void button(ModelSetBase<?> set, Object button, Object minecraft, int mouseX, int mouseY) {
            com.portofino.realtrainmodunofficial.client.render.ModelSetGui.button(set, (jp.ngt.rtm.gui.GuiButtonSelectModel) button, minecraft, mouseX, mouseY);
        }

        static void gui(ModelSetBase<?> set) {
            com.portofino.realtrainmodunofficial.client.render.ModelSetGui.model(set);
        }

        static jp.ngt.rtm.render.ModelObject[] bogies(Object definition) {
            return com.portofino.realtrainmodunofficial.client.render.ModelSetModels.bogies(definition);
        }
    }

    public abstract T getDummyConfig();

    public boolean isDummy() {
        return this.isDummyModel;
    }

    protected ResourceLocation getSoundResource(String path) {
        if (path != null && !path.isEmpty()) {
            String domain = "rtm";
            String file = path;
            if (path.contains(":")) {
                String[] sa = path.split(":", 2);
                domain = sa[0];
                file = sa[1];
            }
            return ModelPackManager.INSTANCE.getResource(domain, file).toReal();
        }
        return null;
    }

    private jp.ngt.rtm.entity.util.CollisionObj collisionObj;
    private boolean collisionLoaded;
    /** 面が全部そろった */
    private boolean collisionFinished, collisionMissing;

    /** 1.12.2: collisionParts の面。無ければ null */
    public synchronized jp.ngt.rtm.entity.util.CollisionObj getCollisionObj() {
        if (!this.collisionLoaded) {
            this.collisionLoaded = true;
            this.collisionObj = this.cfg instanceof ModelConfig config && !this.isDummyModel ? jp.ngt.rtm.entity.util.CollisionHelper.load(config) : null;
            this.collisionMissing = this.collisionObj == null && this.cfg instanceof ModelConfig config && !this.isDummyModel
                && config.collisionParts != null && config.collisionParts.length > 0;
        }
        return this.collisionObj;
    }

    /** 面が要るのにモデルを読めなかった */
    public boolean isCollisionMissing() {
        this.getCollisionObj();
        return this.collisionMissing;
    }

    /** status: 1 なら部品の終わり、2 なら全部の終わり */
    public void addColFace(String partsName, jp.ngt.rtm.entity.util.ColFace face, byte status) {
        if (this.collisionFinished) {
            return;
        }
        if (this.getCollisionObj() == null) {
            this.collisionObj = new jp.ngt.rtm.entity.util.CollisionObj();
        }
        this.collisionObj.addColFace(partsName, face, status);
        this.collisionFinished = status == 2;
    }
}
