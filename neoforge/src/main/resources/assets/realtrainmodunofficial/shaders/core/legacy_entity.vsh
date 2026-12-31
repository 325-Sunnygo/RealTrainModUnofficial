#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;

uniform vec3 Light0_Direction;
uniform vec3 Light1_Direction;

out float vertexDistance;
out vec4 vertexColor;
uniform int LegacyLighting;
uniform vec2 LegacyUvOffset;
out vec4 lightMapColor;
out vec4 overlayColor;
out vec2 texCoord0;

// 視点 → ワールドの向き (円柱形の霧用)
uniform mat4 LegacyFogView;

invariant gl_Position;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    vertexDistance = fog_distance((LegacyFogView * ModelViewMat * vec4(Position, 1.0)).xyz, FogShape);
    vertexColor = Color;
    if (LegacyLighting == 1) {
        float light = 0.4 + 0.6 * (max(0.0, dot(Light0_Direction, Normal)) + max(0.0, dot(Light1_Direction, Normal)));
        vertexColor.rgb = min(vec3(1.0), vertexColor.rgb * light);
    }
    lightMapColor = texelFetch(Sampler2, UV2 / 16, 0);
    overlayColor = texelFetch(Sampler1, UV1, 0);
    texCoord0 = UV0 + LegacyUvOffset;
}
