package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * シム: コアシェーダーの登録。
 * 1.21.1 のバニラにはコアシェーダーを mod から足す仕組みが無い。
 */
public class RegisterShadersEvent extends Event {

    /** 登録したいシェーダー。NeoForge の new ShaderInstance(...) と同じ並びで受ける。 */
    public record Shader(Object resourceProvider, ResourceLocation id, VertexFormat format) {
    }

    public record Declaration(ResourceLocation id, VertexFormat format, Consumer<ShaderInstance> sink) {
    }

    private final List<Declaration> declarations = new ArrayList<>();

    /** 実際の読み込みは Fabric が行う。 */
    public Object getResourceProvider() {
        return null;
    }

    public void registerShader(Shader shader, Consumer<ShaderInstance> sink) {
        this.declarations.add(new Declaration(shader.id(), shader.format(), sink));
    }

    /** エントリポイントが Fabric へ流すために読む。 */
    public List<Declaration> getDeclarations() {
        return this.declarations;
    }
}
