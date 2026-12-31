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
uniform int uStream;
uniform vec2 uTextureOffset;
uniform vec4 uModulator;
uniform int uDiffuse;
uniform int uLit;
uniform vec3 uLight0;
uniform vec3 uLight1;
uniform int uFogShape;

// 室内灯 (カメラ基準)
uniform int uLamps;
uniform vec3 uLamp[4];
uniform vec3 uLampColor;

out vec2 vTexture;
out vec4 vColor;
out vec3 vLightMap;
out float vDistance;
flat out vec4 vOverlay;

// 車体・灯・窓は同じ面を描くので深度を揃える
invariant gl_Position;

void main() {
    int piece = uStream == 1 ? 0 : int(aPiece);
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
    if (uDiffuse == 1) {
        // 法線用の行列 (逆転置)
        vec3 a = cross(row1.xyz, row2.xyz), b = cross(row2.xyz, row0.xyz), c = cross(row0.xyz, row1.xyz);
        vec3 normal = vec3(dot(a, aNormal), dot(b, aNormal), dot(c, aNormal));
        if (dot(row0.xyz, a) < 0.0) normal = -normal;
        float size = dot(normal, normal);
        // 向きの無い面は環境光だけ (本家)
        normal = size > 1.0e-24 ? normal * inversesqrt(size) : vec3(0.0);
        // 環境光 0.4、室内灯があれば上からの光は消える
        vec3 light = vec3(0.4);
        if (uLamps == 0) light += 0.6 * (max(0.0, dot(uLight0, normal)) + max(0.0, dot(uLight1, normal)));
        for (int i = 0; i < uLamps; i++) light += uLampColor * max(0.0, dot(normal, normalize(uLamp[i] - position)));
        color.rgb = clamp(color.rgb * light, 0.0, 1.0);
    }
    vColor = color;
    vLightMap = uLit == 0 ? vec3(1.0) : texelFetch(uLightMap, max(ivec2(look.zw), ivec2(aLight)) / 16, 0).rgb;
    vOverlay = uStream == 1 ? texelFetch(uOverlayMap, ivec2(int(aPiece) & 15, int(aPiece) >> 4), 0) : vec4(0.0, 0.0, 0.0, 1.0);
    vTexture = aTexture + uTextureOffset;
}
