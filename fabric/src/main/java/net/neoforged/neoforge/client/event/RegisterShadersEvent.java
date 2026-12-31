package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** シェーダーの登録 */
public class RegisterShadersEvent extends Event {

    public record Shader(Object resourceProvider, ResourceLocation id, VertexFormat format) {
    }

    public record Declaration(ResourceLocation id, VertexFormat format, Consumer<ShaderInstance> sink) {
    }

    private final List<Declaration> declarations = new ArrayList<>();

    public Object getResourceProvider() {
        return null;
    }

    public void registerShader(Shader shader, Consumer<ShaderInstance> sink) {
        this.declarations.add(new Declaration(shader.id(), shader.format(), sink));
    }

    public List<Declaration> getDeclarations() {
        return this.declarations;
    }
}
