package jp.ngt.rtm.modelpack.texture;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import jp.ngt.rtm.modelpack.texture.TextureManager.TexturePropertyType;

/** 画像を選べる物 */
public interface ITextureHolder<T extends TextureProperty> {
    T getProperty();

    void setTexture(String name);

    TexturePropertyType getType();

    /** 看板・旗・標識でなければ null */
    static ITextureHolder<TextureProperty> of(Object target) {
        TexturePropertyType type = target instanceof InstalledObjectBlockEntity tile ? TexturePropertyType.of(tile.getCategory()) : null;
        return type == null ? null : new ITextureHolder<>() {
            @Override
            public TextureProperty getProperty() {
                return ((InstalledObjectBlockEntity) target).getProperty();
            }

            @Override
            public void setTexture(String name) {
                ((InstalledObjectBlockEntity) target).setTexture(name);
            }

            @Override
            public TexturePropertyType getType() {
                return type;
            }
        };
    }
}
