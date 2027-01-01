in vec3 aPosition;
in vec2 aTexture;
in vec3 aNormal;
in vec4 aColor;
in uint aPiece;
in uvec2 aLight;

// 1 つにつき 4 画素: 行列 3 行、色・α・明るさ
uniform samplerBuffer uInstances;
uniform isamplerBuffer uTable;
uniform sampler2D uLightMap;
uniform sampler2D uOverlayMap;

uniform mat4 uViewProjection;
uniform int uBase;
uniform int uStride;
// 0: ピースごとの行, 1: 1 行だけ (頂点は毎回送る物), 2: どのピースも同じ行
uniform int uMode;
uniform vec2 uTextureOffset;
uniform vec4 uModulator;
// 0: 光を受けない, 1: 本家, 2: Minecraft
uniform int uDiffuse;
uniform int uLit;
uniform vec3 uLight0;
uniform vec3 uLight1;
uniform int uFogShape;

// 室内灯 (カメラ基準)
uniform int uLamps;
uniform vec3 uLamp[4];
uniform vec3 uLampColor;

// 前後の明るさの勾配 (カメラ基準)
uniform int uSlope;
uniform vec4 uSlopeBlock;
uniform vec4 uSlopeSky;
uniform vec2 uSlopeFrom;

out vec2 vTexture;
out vec4 vColor;
out vec3 vLightMap;
out float vDistance;
#ifndef PLAIN
flat out vec4 vOverlay;
#endif

// 車体・灯・窓は同じ面を描くので深度を揃える
invariant gl_Position;

// 段の間もなめらかに
vec3 lightMap(vec2 level) {
    vec2 at = clamp(level, 0.0, 240.0) / 16.0;
    ivec2 low = ivec2(at), high = min(low + 1, 15);
    vec2 part = at - vec2(low);
    return mix(mix(texelFetch(uLightMap, low, 0).rgb, texelFetch(uLightMap, ivec2(high.x, low.y), 0).rgb, part.x),
        mix(texelFetch(uLightMap, ivec2(low.x, high.y), 0).rgb, texelFetch(uLightMap, high, 0).rgb, part.x), part.y);
}

void main() {
    int piece = uMode == 0 ? int(aPiece) : 0;
    int instance = (texelFetch(uTable, uBase + piece + gl_InstanceID * uStride).r - 1) * 4;
    vec4 row0 = texelFetch(uInstances, instance);
    vec4 row1 = texelFetch(uInstances, instance + 1);
    vec4 row2 = texelFetch(uInstances, instance + 2);
    vec4 look = texelFetch(uInstances, instance + 3);

    vec4 local = vec4(aPosition, 1.0);
    vec3 position = vec3(dot(row0, local), dot(row1, local), dot(row2, local));
    gl_Position = uViewProjection * vec4(position, 1.0);
    vDistance = uFogShape == 0 ? length(position) : max(length(position.xz), abs(position.y));

    float blue = floor(look.x / 65536.0);
    float green = floor((look.x - blue * 65536.0) / 256.0);
    vec4 color = aColor;
    color *= vec4(vec3(look.x - blue * 65536.0 - green * 256.0, green, blue) / 255.0, look.y / 255.0) * uModulator;
    if (uDiffuse != 0) {
        // 法線用の行列 (逆転置)
        vec3 a = cross(row1.xyz, row2.xyz), b = cross(row2.xyz, row0.xyz), c = cross(row0.xyz, row1.xyz);
        vec3 normal = vec3(dot(a, aNormal), dot(b, aNormal), dot(c, aNormal));
        if (dot(row0.xyz, a) < 0.0) normal = -normal;
        float size = dot(normal, normal);
        // 向きの無い面は環境光だけ (本家)
        normal = size > 1.0e-24 ? normal * inversesqrt(size) : vec3(0.0);
        // 環境光 0.4、室内灯があれば上からの光は消える
        vec3 light = vec3(0.4);
#ifndef PLAIN
        if (uLamps == 0)
#endif
        light += 0.6 * (max(0.0, dot(uLight0, normal)) + max(0.0, dot(uLight1, normal)));
#ifndef PLAIN
        for (int i = 0; i < uLamps; i++) light += uLampColor * max(0.0, dot(normal, normalize(uLamp[i] - position)));
#endif
        if (uDiffuse == 2) light = min(light, 1.0);
        color.rgb = clamp(color.rgb * light, 0.0, 1.0);
    }
    vColor = color;
    ivec2 level = max(ivec2(look.zw), ivec2(aLight));
    if (uLit == 0) vLightMap = vec3(1.0);
#ifndef PLAIN
    else if (uSlope == 1 && level == ivec2(uSlopeFrom)) vLightMap = lightMap(vec2(dot(uSlopeBlock, vec4(position, 1.0)), dot(uSlopeSky, vec4(position, 1.0))));
#endif
    else vLightMap = texelFetch(uLightMap, level / 16, 0).rgb;
#ifndef PLAIN
    vOverlay = uMode == 1 ? texelFetch(uOverlayMap, ivec2(int(aPiece) & 15, int(aPiece) >> 4), 0) : vec4(0.0, 0.0, 0.0, 1.0);
#endif
    vTexture = aTexture + uTextureOffset;
}
