package jp.ngt.mccompat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.resources.language.I18n;

import java.util.function.Function;

/** GameSettings.Options */
public enum GameOption {
    INVERT_MOUSE("options.invertMouse", Options::invertYMouse), SENSITIVITY("options.sensitivity", Options::sensitivity), FOV("options.fov", Options::fov),
    GAMMA("options.gamma", Options::gamma), SATURATION("options.saturation", null), RENDER_DISTANCE("options.renderDistance", Options::renderDistance),
    VIEW_BOBBING("options.viewBobbing", Options::bobView), ANAGLYPH("options.anaglyph", null), ADVANCED_OPENGL("options.advancedOpengl", null),
    FRAMERATE_LIMIT("options.framerateLimit", Options::framerateLimit), FBO_ENABLE("options.fboEnable", null), RENDER_CLOUDS("options.renderClouds", Options::cloudStatus),
    GRAPHICS("options.graphics", Options::graphicsMode), AMBIENT_OCCLUSION("options.ao", Options::ambientOcclusion), GUI_SCALE("options.guiScale", Options::guiScale),
    PARTICLES("options.particles", Options::particles), CHAT_VISIBILITY("options.chat.visibility", Options::chatVisibility), CHAT_COLOR("options.chat.color", Options::chatColors),
    CHAT_LINKS("options.chat.links", Options::chatLinks), CHAT_OPACITY("options.chat.opacity", Options::chatOpacity), CHAT_LINKS_PROMPT("options.chat.links.prompt", Options::chatLinksPrompt),
    SNOOPER_ENABLED("options.snooper", null), USE_FULLSCREEN("options.fullscreen", Options::fullscreen), ENABLE_VSYNC("options.vsync", Options::enableVsync),
    USE_VBO("options.vbo", null), TOUCHSCREEN("options.touchscreen", Options::touchscreen), CHAT_SCALE("options.chat.scale", Options::chatScale),
    CHAT_WIDTH("options.chat.width", Options::chatWidth), CHAT_HEIGHT_FOCUSED("options.chat.height.focused", Options::chatHeightFocused),
    CHAT_HEIGHT_UNFOCUSED("options.chat.height.unfocused", Options::chatHeightUnfocused), MIPMAP_LEVELS("options.mipmapLevels", Options::mipmapLevels),
    ANISOTROPIC_FILTERING("options.anisotropicFiltering", null), FORCE_UNICODE_FONT("options.forceUnicodeFont", Options::forceUnicodeFont),
    REDUCED_DEBUG_INFO("options.reducedDebugInfo", Options::reducedDebugInfo), ENTITY_SHADOWS("options.entityShadows", Options::entityShadows),
    MAIN_HAND("options.mainHand", Options::mainHand), ATTACK_INDICATOR("options.attackIndicator", Options::attackIndicator), ENABLE_WEAK_ATTACKS("options.enableWeakAttacks", null),
    SHOW_SUBTITLES("options.showSubtitles", Options::showSubtitles), REALMS_NOTIFICATIONS("options.realmsNotifications", Options::realmsNotifications),
    AUTO_JUMP("options.autoJump", Options::autoJump), NARRATOR("options.narrator", Options::narrator);

    private final String key;
    private final Function<Options, OptionInstance<?>> option;

    /** option が null の物は今は無い設定 */
    GameOption(String key, Function<Options, OptionInstance<?>> option) {
        this.key = key;
        this.option = option;
    }

    @SuppressWarnings("unchecked")
    private OptionInstance<Object> instance() {
        return this.option == null ? null : (OptionInstance<Object>) this.option.apply(Minecraft.getInstance().options);
    }

    public float get() {
        return this.option == null ? 0.0F : number(this.instance().get());
    }

    private static float number(Object value) {
        return value instanceof Number number ? number.floatValue() : value instanceof Enum<?> e ? e.ordinal() : Boolean.TRUE.equals(value) ? 1.0F : 0.0F;
    }

    public void set(float value) {
        if (this.option != null) {
            OptionInstance<Object> target = this.instance();
            target.set(switch (target.get()) {
                case Double ignored -> (double) value;
                case Integer ignored -> (int) value;
                case Enum<?> e -> e.getDeclaringClass().getEnumConstants()[Math.floorMod((int) value, e.getDeclaringClass().getEnumConstants().length)];
                default -> value != 0.0F;
            });
        }
    }

    /** ボタンを押した時と同じ */
    public void step(int step) {
        boolean flag = this.option != null && this.instance().get() instanceof Boolean;
        this.set(flag ? 1.0F - this.get() : this.get() + step);
        Minecraft.getInstance().options.save();
    }

    public String text() {
        Object value = this.option == null ? false : this.instance().get();
        return I18n.get(this.key) + ": " + (value instanceof Boolean on ? I18n.get(on ? "options.on" : "options.off") : String.valueOf(value));
    }

    /** returnEnumOrdinal, getEnumString */
    public int func_74381_c() { return this.ordinal(); }

    public String func_74378_d() { return this.key; }

    /** getEnumFloat, getEnumBoolean */
    public boolean func_74380_a() { return this.option != null && this.instance().get() instanceof Number; }

    public boolean func_74382_b() { return this.option != null && this.instance().get() instanceof Boolean; }

    /** getEnumOptions */
    public static GameOption func_74379_a(int ordinal) { return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : null; }

    /** getValueMin, getValueMax */
    public float func_186707_e() {
        return switch (this) {
            case FOV -> 30.0F;
            case RENDER_DISTANCE -> 2.0F;
            case FRAMERATE_LIMIT -> 10.0F;
            default -> 0.0F;
        };
    }

    public float func_148267_f() {
        return switch (this) {
            case FOV -> 110.0F;
            case RENDER_DISTANCE -> 32.0F;
            case FRAMERATE_LIMIT -> 260.0F;
            case MIPMAP_LEVELS -> 4.0F;
            default -> 1.0F;
        };
    }

    /** setValueMax。今は決まっている */
    public void func_148263_a(float value) { }

    /** normalizeValue, denormalizeValue, snapToStepClamp */
    public float func_148266_c(float value) { return Math.clamp((this.func_148268_e(value) - this.func_186707_e()) / (this.func_148267_f() - this.func_186707_e()), 0.0F, 1.0F); }

    public float func_148262_d(float value) { return this.func_148268_e(this.func_186707_e() + (this.func_148267_f() - this.func_186707_e()) * Math.clamp(value, 0.0F, 1.0F)); }

    public float func_148268_e(float value) {
        float step = this == FRAMERATE_LIMIT ? 10.0F : this == FOV || this == RENDER_DISTANCE || this == MIPMAP_LEVELS ? 1.0F : 0.0F;
        return Math.clamp(step == 0.0F ? value : Math.round(value / step) * step, this.func_186707_e(), this.func_148267_f());
    }
}
