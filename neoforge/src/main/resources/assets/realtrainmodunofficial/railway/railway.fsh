uniform sampler2D uTexture;
uniform int uTextured;
uniform int uFog;
uniform float uFogStart;
uniform float uFogEnd;
uniform vec4 uFogColor;
#if ALPHA == 4
uniform int uAlphaFunction;
uniform float uAlphaReference;
#endif

in vec2 vTexture;
in vec4 vColor;
in vec3 vLightMap;
in float vDistance;
#ifndef PLAIN
flat in vec4 vOverlay;
#endif

out vec4 fragColor;

void main() {
    vec4 color = uTextured == 1 ? texture(uTexture, vTexture) : vec4(1.0);
    color *= vColor;
#if ALPHA != 0
    // 不透明の端だけ補間の誤差を直す
    float alpha = clamp(color.a, 0.0, 1.0);
    if (alpha >= 0.99999994) alpha = 1.0;
#if ALPHA == 1
    if (alpha != 1.0) discard;
#elif ALPHA == 2
    if (alpha >= 1.0) discard;
#elif ALPHA == 3
    if (alpha <= 0.1) discard;
#else
    bool pass = uAlphaFunction == 519
        || uAlphaFunction == 513 && alpha < uAlphaReference
        || uAlphaFunction == 514 && alpha == uAlphaReference
        || uAlphaFunction == 515 && alpha <= uAlphaReference
        || uAlphaFunction == 516 && alpha > uAlphaReference
        || uAlphaFunction == 517 && alpha != uAlphaReference
        || uAlphaFunction == 518 && alpha >= uAlphaReference;
    if (!pass) discard;
#endif
#endif
#ifndef PLAIN
    color.rgb = mix(vOverlay.rgb, color.rgb, vOverlay.a);
#endif
    color.rgb *= vLightMap;
    if (uFog == 1 && vDistance > uFogStart) {
        float fog = vDistance < uFogEnd ? smoothstep(uFogStart, uFogEnd, vDistance) : 1.0;
        color.rgb = mix(color.rgb, uFogColor.rgb, fog * uFogColor.a);
    }
    fragColor = color;
}
