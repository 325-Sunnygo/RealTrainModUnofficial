#version 150

uniform sampler2D Sampler0;   // 今の絵
uniform sampler2D Sampler1;   // 前の絵
uniform float Blend;          // 前の絵を残す割合

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec3 cur  = texture(Sampler0, texCoord).rgb;
    vec3 prev = texture(Sampler1, texCoord).rgb;
    fragColor = vec4(mix(cur, prev, Blend), 1.0);
}
