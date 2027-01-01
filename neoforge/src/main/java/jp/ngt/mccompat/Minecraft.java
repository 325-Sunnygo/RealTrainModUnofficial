package jp.ngt.mccompat;

/** 旧 Minecraft */
public final class Minecraft {
    private static final Minecraft INSTANCE = new Minecraft();
    private static final TextureManagerCompat TEXTURE_MANAGER = new TextureManagerCompat();
    private static final LanguageManagerCompat LANGUAGE_MANAGER = new LanguageManagerCompat();
    private static final SoundHandlerCompat SOUND_HANDLER = new SoundHandlerCompat();

    public int field_71443_c=854,field_71440_d=480;
    public final GameSettingsCompat field_71474_y=new GameSettingsCompat();
    public final FontRendererCompat field_71466_p=new FontRendererCompat();
    public static final class GameSettingsCompat {public int field_74335_Z;}
    public static final class FontRendererCompat {
        private boolean unicode,bidi;
        /** setUnicodeFlag, getUnicodeFlag: 細い字 */
        public void func_78264_a(boolean on) {this.unicode=on;}
        public boolean func_82883_a() {return this.unicode||net.minecraft.client.Minecraft.getInstance().options.forceUnicodeFont().get();}
        /** setBidiFlag, getBidiFlag */
        public void func_78275_b(boolean on) {this.bidi=on;}
        public boolean func_78260_a() {return this.bidi;}
        private net.minecraft.network.chat.Component styled(String text) {
            return net.minecraft.network.chat.Component.literal(text).withStyle(style->style.withFont(net.minecraft.client.Minecraft.UNIFORM_FONT));
        }
        public int func_78256_a(String text) {
            var font=net.minecraft.client.Minecraft.getInstance().font;
            return text==null?0:this.unicode?font.width(this.styled(text)):font.width(text);
        }
        public int func_78261_a(String text,float x,float y,int color) {return draw(text,x,y,color,true);}
        public int func_78276_b(String text,int x,int y,int color) {return draw(text,x,y,color,false);}
        /** drawStringWithShadow */
        public int func_175063_a(String text,float x,float y,int color) {return draw(text,x,y,color,true);}
        public int func_175065_a(String text,float x,float y,int color,boolean shadow) {return draw(text,x,y,color,shadow);}
        public int func_85187_a(String text,int x,int y,int color,boolean shadow) {return draw(text,x,y,color,shadow);}
        /** getCharWidth */
        public int func_78263_a(char c) {return func_78256_a(String.valueOf(c));}
        /** trimStringToWidth */
        public String func_78269_a(String text,int width) {return net.minecraft.client.Minecraft.getInstance().font.plainSubstrByWidth(text,width);}
        public String func_78262_a(String text,int width,boolean reverse) {return net.minecraft.client.Minecraft.getInstance().font.plainSubstrByWidth(text,width,reverse);}
        /** listFormattedStringToWidth */
        public java.util.List<String> func_78271_c(String text,int width) {
            return net.minecraft.client.Minecraft.getInstance().font.getSplitter().splitLines(text,width,net.minecraft.network.chat.Style.EMPTY)
                .stream().map(net.minecraft.network.chat.FormattedText::getString).toList();
        }
        /** drawSplitString */
        public void func_78279_b(String text,int x,int y,int width,int color) {for(String line:func_78271_c(text,width)) {draw(line,x,y,color,false);y+=field_78288_b;}}
        public int func_78267_b(String text,int width) {return field_78288_b*func_78271_c(text,width).size();}
        /** FONT_HEIGHT */
        public final int field_78288_b=9;
        private int draw(String text,float x,float y,int color,boolean shadow) {
            var r=jp.ngt.ngtlib.renderer.GLRecorder.active();if(r!=null&&text!=null)r.drawText(this.unicode?this.styled(text):text,x,y,color,shadow);
            return (int)x+func_78256_a(text);
        }
    }
    /** currentScreen */
    public Object getField_71462_r() { return net.minecraft.client.Minecraft.getInstance().screen; }
    public PlayerCompat field_71439_g;
    /** theWorld */
    public WorldCompat field_71441_e;
    /** entityRenderer */
    public final EntityRendererCompat field_71460_t = new EntityRendererCompat();

    /** field_71456_v */
    public final GuiIngameCompat field_71456_v = new GuiIngameCompat();

    public static final class GuiIngameCompat {
        private final GuiNewChatCompat chat = new GuiNewChatCompat();

        /** getChatGUI */
        public GuiNewChatCompat func_146158_b() {
            return this.chat;
        }
    }

    public static final class GuiNewChatCompat {
        /** getChatOpen */
        public boolean func_146241_e() {
            try {
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
                return mc != null
                    && mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen;
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    public static final class EntityRendererCompat {
        public void func_78483_a(double partialTicks) {
        }

        public void func_78463_b(double partialTicks) {
            jp.ngt.ngtlib.renderer.GLRecorder r = jp.ngt.ngtlib.renderer.GLRecorder.active();
            if (r != null) {
                r.brightness(-1);
            }
        }

        /** disableLightmap */
        public void func_175072_h() {
        }

        public void func_180436_i() {
            func_78463_b(0.0D);
        }
    }

    private Minecraft() {
    }

    /** getMinecraft */
    public static Minecraft func_71410_x() {
        return INSTANCE;
    }

    public static Minecraft getInstanceCompat() {
        return INSTANCE;
    }

    public static void refresh() {
        try {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            INSTANCE.field_71443_c=mc.getWindow().getWidth();INSTANCE.field_71440_d=mc.getWindow().getHeight();
            INSTANCE.field_71474_y.field_74335_Z=mc.options.guiScale().get();
            if (mc.player != null) {
                INSTANCE.field_71439_g = PlayerCompat.of(mc.player);
                INSTANCE.field_71439_g.refresh();
            } else {
                INSTANCE.field_71439_g = PlayerCompat.EMPTY;
            }
            if (mc.level != null && (INSTANCE.field_71441_e == null || INSTANCE.field_71441_e.getLevel() != mc.level)) {
                INSTANCE.field_71441_e = new WorldCompat(mc.level);
            }
        } catch (Throwable ignored) {
        }
    }

    /** getLanguageManager */
    public LanguageManagerCompat func_135016_M() {
        return LANGUAGE_MANAGER;
    }

    public static final class LanguageManagerCompat {
        /** getCurrentLanguage */
        public LanguageCompat func_135041_c() {
            return new LanguageCompat();
        }
    }

    public static final class LanguageCompat {
        /** getLanguageCode */
        public String func_135034_a() {
            try {
                return net.minecraft.client.Minecraft.getInstance().getLanguageManager().getSelected();
            } catch (Throwable t) {
                return "en_us";
            }
        }
    }

    /** getSoundHandler */
    public SoundHandlerCompat func_147118_V() {
        return SOUND_HANDLER;
    }

    public static final class SoundHandlerCompat {
        /** isSoundPlaying */
        public boolean func_147692_c(Object sound) {
            if (sound instanceof net.minecraft.client.resources.sounds.SoundInstance instance) {
                try {
                    return net.minecraft.client.Minecraft.getInstance().getSoundManager().isActive(instance);
                } catch (Throwable ignored) {
                }
            }
            return false;
        }

        /** playSound */
        public void func_147682_a(Object sound) {
            if (sound instanceof net.minecraft.client.resources.sounds.SoundInstance instance) {
                try {
                    net.minecraft.client.Minecraft.getInstance().getSoundManager().play(instance);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /** getTextureManager */
    public TextureManagerCompat func_110434_K() {
        return TEXTURE_MANAGER;
    }

    public static final class TextureManagerCompat {
        /** getDynamicTextureLocation */
        public Object func_110578_a(String name, Object dynamicTexture) {
            return dynamicTexture instanceof DynamicTexture dynamic ? dynamic.location() : null;
        }

        /** bindTexture */
        public void func_110577_a(Object rl) {
            jp.ngt.ngtlib.util.NGTUtilClient.bindTexture(rl);
        }
    }
}
