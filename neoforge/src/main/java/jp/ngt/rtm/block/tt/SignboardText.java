package jp.ngt.rtm.block.tt;

import com.portofino.realtrainmodunofficial.client.signboard.SignboardTextRenderer;
import com.portofino.realtrainmodunofficial.client.signboard.tt.StationTimeTable;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.renderer.media.FontImage;
import jp.ngt.ngtlib.util.NGTUtil;
import jp.ngt.ngtlib.util.NGTUtilClient;

/** 看板の文字 1 行 (1.12.2) */
public class SignboardText extends com.portofino.realtrainmodunofficial.signboard.SignboardText {
    private final StationTimeTable timeTable;

    public SignboardText(boolean isClient, StationTimeTable timeTable) {
        this.timeTable = timeTable;
    }

    public static SignboardText readFromNBT(Object nbt, StationTimeTable timeTable) {
        SignboardText text = new SignboardText(!NGTUtil.isServer(), timeTable);
        text.copyFrom(load(NBTTagCompound.unwrap(nbt)));
        return text;
    }

    public NBTTagCompound writeToNBT() {
        return new NBTTagCompound(this.save());
    }

    private void copyFrom(com.portofino.realtrainmodunofficial.signboard.SignboardText other) {
        this.text = other.text;
        this.font = other.font;
        this.style = other.style;
        this.color = other.color;
        this.posU = other.posU;
        this.posV = other.posV;
        this.size = other.size;
        this.width = other.width;
        this.animeType = other.animeType;
        this.animeSpeed = other.animeSpeed;
    }

    /** 今出ている文字。時刻表なら次の列車 */
    public FontImage getText() {
        String shown;
        if (this.isTimeTableMode()) {
            int train = this.timeTable.getMatchTrainIndex(this.timeTable.track) + this.getTimeTableOffset();
            shown = this.timeTable.getData(train, this.getTimeTableColumn());
        } else {
            shown = this.splitTexts()[0];
        }
        return FontImage.create(shown, this.font, this.style, this.color, IMAGE_SIZE, !NGTUtil.isServer());
    }

    public String getRawText() {
        return this.text;
    }

    public void setText(String text, String font, int style, int color, boolean isClient) {
        this.text = text;
        this.font = font;
        this.style = style;
        this.color = color;
    }

    @Override
    public SignboardText copy() {
        SignboardText text = new SignboardText(true, this.timeTable);
        text.copyFrom(this);
        return text;
    }

    public void render(float x, float y, float z, float scale) {
        var frame = SignboardTextRenderer.frameFor(this, this.timeTable.getSetting());
        if (!frame.shouldDraw()) {
            return;
        }
        float w = frame.width() * scale, h = this.size * scale;
        NGTUtilClient.bindTexture(frame.image().getTexture());
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x + w, y + h, z, frame.maxU(), 1.0F);
        tessellator.addVertexWithUV(x + w, y, z, frame.maxU(), 0.0F);
        tessellator.addVertexWithUV(x, y, z, frame.minU(), 0.0F);
        tessellator.addVertexWithUV(x, y + h, z, frame.minU(), 1.0F);
        tessellator.draw();
    }
}
