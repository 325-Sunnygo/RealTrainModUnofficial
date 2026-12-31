#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in float vertexDistance;
in vec4 vertexColor;
uniform int LegacyAlphaFunction;
uniform float LegacyAlphaReference;
uniform int LegacyTexture;
uniform int LegacyFog;

// 不透明の端だけ補間の誤差を直す
bool legacyAlphaPass(float alpha) {
    alpha = clamp(alpha, 0.0, 1.0);
    if (alpha >= 0.99999994) alpha = 1.0;
    float reference = LegacyAlphaReference;
    if (LegacyAlphaFunction == 512) return false;
    if (LegacyAlphaFunction == 513) return alpha < reference;
    if (LegacyAlphaFunction == 514) return alpha == reference;
    if (LegacyAlphaFunction == 515) return alpha <= reference;
    if (LegacyAlphaFunction == 516) return alpha > reference;
    if (LegacyAlphaFunction == 517) return alpha != reference;
    if (LegacyAlphaFunction == 518) return alpha >= reference;
    return true;
}
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec4 color = LegacyTexture == 0 ? vec4(1.0) : texture(Sampler0, texCoord0);
    color *= vertexColor * ColorModulator;
    if (!legacyAlphaPass(color.a)) discard;
    color.rgb = mix(overlayColor.rgb, color.rgb, overlayColor.a);
    color *= lightMapColor;
    fragColor = LegacyFog == 0 ? color : linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}
