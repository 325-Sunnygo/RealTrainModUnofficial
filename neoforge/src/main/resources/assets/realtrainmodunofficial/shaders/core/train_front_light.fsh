#version 150

#define MAX_LIGHTS 16

uniform sampler2D Sampler0;
uniform mat4 Projection;
uniform mat4 ProjectionInverse;
uniform int LightCount;
uniform vec3 LightPos[MAX_LIGHTS];
uniform vec3 LightDir[MAX_LIGHTS];
uniform vec4 LightParam[MAX_LIGHTS];

in vec2 uv;
out vec4 fragColor;

const int STEPS = 24;
const float THICKNESS = 2.0;
const float NEAR_SKIP = 6.0;
const float NEAR_FADE_START = 2.0;
const float NEAR_FADE_END = 12.0;

vec3 viewPos(vec2 at, float depth) {
    vec4 pos = ProjectionInverse * vec4(vec3(at, depth) * 2.0 - 1.0, 1.0);
    return pos.xyz / pos.w;
}

float rand(vec2 p) {
    return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715))));
}

// 光までの間に物があれば 0
float shadow(vec3 P, vec3 L, float jitter) {
    float bias = 0.03 + 0.01 * (-P.z);
    float len = length(L - P);
    for (int i = 0; i < STEPS; ++i) {
        float t = (float(i) + jitter + 0.5) / float(STEPS);
        if ((1.0 - t) * len < NEAR_SKIP) return 1.0;
        vec3 S = mix(P, L, t);
        if (S.z > -0.05) return 1.0;
        vec4 clip = Projection * vec4(S, 1.0);
        vec2 at = clip.xy / clip.w * 0.5 + 0.5;
        if (at.x < 0.0 || at.x > 1.0 || at.y < 0.0 || at.y > 1.0) return 1.0;
        float d = textureLod(Sampler0, at, 0.0).r;
        if (d >= 1.0) continue;
        float diff = viewPos(at, d).z - S.z;
        if (diff > bias && diff < THICKNESS) return 0.0;
    }
    return 1.0;
}

void main() {
    float depth = texture(Sampler0, uv).r;
    vec3 P = viewPos(uv, depth);
    vec3 N = normalize(cross(dFdx(P), dFdy(P)));
    if (depth >= 1.0) discard;
    if (dot(N, P) > 0.0) N = -N;

    float jitter = rand(gl_FragCoord.xy);
    float sum = 0.0;
    for (int i = 0; i < LightCount; ++i) {
        vec4 prm = LightParam[i];
        vec3 toL = LightPos[i] - P;
        float dist = length(toL);
        if (dist > prm.x) continue;
        vec3 dir = toL / dist;
        float spot = smoothstep(prm.z, prm.y, dot(-dir, normalize(LightDir[i])));
        if (spot <= 0.0) continue;
        float att = 1.0 - smoothstep(0.0, prm.x, dist);
        float strength = spot * att * att * (0.25 + 0.75 * max(dot(N, dir), 0.0));
        strength *= smoothstep(NEAR_FADE_START, NEAR_FADE_END, dist);
        if (strength <= 0.001) continue;
        sum += strength * shadow(P, LightPos[i], jitter) * prm.w;
    }
    fragColor = vec4(vec3(1.0, 0.97, 0.88) * min(sum, 1.0), 1.0);
}
