package com.portofino.realtrainmodunofficial.client.render.gpu;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** GLSL 1.10 / 1.20 を 1.50 に直し、昔の gl_Vertex などをエンジンの値で埋める */
final class OldGlsl {
    static final String[] ATTRIBUTES = {"aPosition", "aTexture", "aNormal", "aColor", "aPiece", "aLight"};
    private static final Pattern VERSION = Pattern.compile("(?m)^[ \\t]*#[ \\t]*version[ \\t]+(\\d+).*$");
    private static final Pattern EXTENSION = Pattern.compile("(?m)^[ \\t]*#[ \\t]*extension\\b.*$");
    private static final Pattern MAIN = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*(void)?\\s*\\)");
    private static final Pattern WORD = Pattern.compile("\\b(gl_[A-Za-z0-9]+|ftransform|attribute|varying|(?:texture|shadow)(?:[123]D(?:Rect)?|Cube)(?:Proj)?(?:Lod)?(?:EXT)?)\\b");

    private static final String SHARED = """
        struct rtmu_Light_t { vec4 ambient, diffuse, specular, position, halfVector; vec3 spotDirection; float spotExponent, spotCutoff, spotCosCutoff, constantAttenuation, linearAttenuation, quadraticAttenuation; };
        struct rtmu_Fog_t { vec4 color; float density, start, end, scale; };
        struct rtmu_Material_t { vec4 emission, ambient, diffuse, specular; float shininess; };
        struct rtmu_LightModel_t { vec4 ambient; };
        uniform mat4 uViewProjection;
        uniform mat4 uView;
        uniform vec3 uLight0;
        uniform vec3 uLight1;
        uniform int uLit;
        uniform vec2 uTextureOffset;
        uniform float uFogStart;
        uniform float uFogEnd;
        uniform vec4 uFogColor;
        rtmu_Light_t rtmu_LightSource[8];
        rtmu_Fog_t rtmu_Fog;
        rtmu_Material_t rtmu_FrontMaterial = rtmu_Material_t(vec4(0.0, 0.0, 0.0, 1.0), vec4(1.0), vec4(1.0), vec4(0.0), 0.0);
        rtmu_LightModel_t rtmu_LightModel = rtmu_LightModel_t(vec4(0.4, 0.4, 0.4, 1.0));
        mat4 rtmu_TextureMatrix[8];
        mat4 rtmu_ProjectionMatrix;
        vec4 rtmu_texture1D(sampler1D s, float c) { return texture(s, c); }
        vec4 rtmu_texture2D(sampler2D s, vec2 c) { return texture(s, c); }
        vec4 rtmu_texture2DLod(sampler2D s, vec2 c, float l) { return textureLod(s, c, l); }
        vec4 rtmu_texture2DProj(sampler2D s, vec3 c) { return textureProj(s, c); }
        vec4 rtmu_texture2DProj(sampler2D s, vec4 c) { return textureProj(s, c); }
        vec4 rtmu_texture3D(sampler3D s, vec3 c) { return texture(s, c); }
        vec4 rtmu_textureCube(samplerCube s, vec3 c) { return texture(s, c); }
        vec4 rtmu_shadow2D(sampler2DShadow s, vec3 c) { return vec4(texture(s, c)); }
        vec4 rtmu_shadow2DProj(sampler2DShadow s, vec4 c) { return vec4(textureProj(s, c)); }
        void rtmu_shared() {
            for (int i = 0; i < 8; i++) {
                rtmu_TextureMatrix[i] = mat4(1.0);
                rtmu_LightSource[i] = rtmu_Light_t(vec4(0.0, 0.0, 0.0, 1.0), vec4(0.0), vec4(0.0), vec4(0.0, 0.0, 1.0, 0.0), vec4(0.0), vec3(0.0, 0.0, -1.0), 0.0, 180.0, -1.0, 1.0, 0.0, 0.0);
            }
            rtmu_LightSource[0].diffuse = rtmu_LightSource[1].diffuse = vec4(0.6, 0.6, 0.6, 1.0);
            rtmu_LightSource[0].position = vec4(mat3(uView) * uLight0, 0.0);
            rtmu_LightSource[1].position = vec4(mat3(uView) * uLight1, 0.0);
            rtmu_TextureMatrix[0][3] = vec4(uTextureOffset, 0.0, 1.0);
            rtmu_TextureMatrix[1] = mat4(0.00390625, 0.0, 0.0, 0.0, 0.0, 0.00390625, 0.0, 0.0, 0.0, 0.0, 0.00390625, 0.0, 0.03125, 0.03125, 0.03125, 1.0);
            rtmu_Fog = rtmu_Fog_t(uFogColor, 1.0, uFogStart, uFogEnd, 1.0 / max(uFogEnd - uFogStart, 0.0001));
            rtmu_ProjectionMatrix = uViewProjection * inverse(uView);
        }
        """;

    private static final String VERTEX = """
        in vec3 aPosition;
        in vec2 aTexture;
        in vec3 aNormal;
        in vec4 aColor;
        in uint aPiece;
        in uvec2 aLight;
        uniform samplerBuffer uInstances;
        uniform isamplerBuffer uTable;
        uniform int uBase;
        uniform int uStride;
        uniform int uStream;
        uniform vec4 uModulator;
        vec4 rtmu_Vertex, rtmu_Color, rtmu_SecondaryColor, rtmu_ClipVertex;
        vec4 rtmu_MultiTexCoord0, rtmu_MultiTexCoord1, rtmu_MultiTexCoord2, rtmu_MultiTexCoord3, rtmu_MultiTexCoord4, rtmu_MultiTexCoord5, rtmu_MultiTexCoord6, rtmu_MultiTexCoord7;
        vec3 rtmu_Normal;
        mat4 rtmu_ModelViewMatrix, rtmu_ModelViewProjectionMatrix, rtmu_ModelViewMatrixInverse;
        mat3 rtmu_NormalMatrix;
        out vec4 rtmu_TexCoord[8];
        out vec4 rtmu_FrontColor;
        out vec4 rtmu_BackColor;
        out vec4 rtmu_FrontSecondaryColor;
        out vec4 rtmu_BackSecondaryColor;
        out float rtmu_FogFragCoord;
        vec4 rtmu_ftransform() { return rtmu_ModelViewProjectionMatrix * rtmu_Vertex; }
        void rtmu_begin() {
            rtmu_shared();
            int instance = (texelFetch(uTable, uBase + (uStream == 1 ? 0 : int(aPiece)) + gl_InstanceID * uStride).r - 1) * 4;
            vec4 look = texelFetch(uInstances, instance + 3);
            mat4 model = transpose(mat4(texelFetch(uInstances, instance), texelFetch(uInstances, instance + 1), texelFetch(uInstances, instance + 2), vec4(0.0, 0.0, 0.0, 1.0)));
            float blue = floor(look.x / 65536.0);
            float green = floor((look.x - blue * 65536.0) / 256.0);
            rtmu_Vertex = vec4(aPosition, 1.0);
            rtmu_Normal = aNormal;
            rtmu_Color = aColor * vec4(vec3(look.x - blue * 65536.0 - green * 256.0, green, blue), look.y) / 255.0 * uModulator;
            rtmu_SecondaryColor = vec4(0.0);
            rtmu_MultiTexCoord0 = vec4(aTexture, 0.0, 1.0);
            rtmu_MultiTexCoord1 = vec4(uLit == 0 ? vec2(240.0) : vec2(max(ivec2(look.zw), ivec2(aLight))), 0.0, 1.0);
            rtmu_MultiTexCoord2 = rtmu_MultiTexCoord3 = rtmu_MultiTexCoord4 = rtmu_MultiTexCoord5 = rtmu_MultiTexCoord6 = rtmu_MultiTexCoord7 = vec4(0.0, 0.0, 0.0, 1.0);
            rtmu_ModelViewMatrix = uView * model;
            rtmu_ModelViewMatrixInverse = inverse(rtmu_ModelViewMatrix);
            rtmu_ModelViewProjectionMatrix = uViewProjection * model;
            rtmu_NormalMatrix = transpose(mat3(rtmu_ModelViewMatrixInverse));
            for (int i = 0; i < 8; i++) rtmu_TexCoord[i] = vec4(0.0, 0.0, 0.0, 1.0);
            rtmu_FrontColor = rtmu_BackColor = rtmu_Color;
            rtmu_FrontSecondaryColor = rtmu_BackSecondaryColor = vec4(0.0);
            rtmu_FogFragCoord = 0.0;
        }
        """;

    private static final String FRAGMENT = """
        uniform int uAlphaFunction;
        uniform float uAlphaReference;
        in vec4 rtmu_TexCoord[8];
        in vec4 rtmu_FrontColor;
        in vec4 rtmu_BackColor;
        in vec4 rtmu_FrontSecondaryColor;
        in vec4 rtmu_BackSecondaryColor;
        in float rtmu_FogFragCoord;
        vec4 rtmu_Color, rtmu_SecondaryColor;
        vec4 rtmu_FragData[8];
        vec4 rtmu_texture1D(sampler1D s, float c, float b) { return texture(s, c, b); }
        vec4 rtmu_texture2D(sampler2D s, vec2 c, float b) { return texture(s, c, b); }
        out vec4 fragColor;
        void rtmu_begin() {
            rtmu_shared();
            rtmu_Color = rtmu_FrontColor;
            rtmu_SecondaryColor = rtmu_FrontSecondaryColor;
            rtmu_FragData[0] = vec4(0.0);
        }
        void rtmu_end() {
            float alpha = clamp(rtmu_FragData[0].a, 0.0, 1.0);
            bool pass = uAlphaFunction == 519
                || uAlphaFunction == 513 && alpha < uAlphaReference
                || uAlphaFunction == 514 && alpha == uAlphaReference
                || uAlphaFunction == 515 && alpha <= uAlphaReference
                || uAlphaFunction == 516 && alpha > uAlphaReference
                || uAlphaFunction == 517 && alpha != uAlphaReference
                || uAlphaFunction == 518 && alpha >= uAlphaReference;
            if (!pass) discard;
            fragColor = rtmu_FragData[0];
        }
        """;

    /** 片方だけのプログラム用 */
    static final String PLAIN_VERTEX = """
        void main() {
            gl_Position = ftransform();
            gl_TexCoord[0] = gl_TextureMatrix[0] * gl_MultiTexCoord0;
            gl_TexCoord[1] = gl_TextureMatrix[1] * gl_MultiTexCoord1;
        }
        """;
    static final String PLAIN_FRAGMENT = """
        uniform sampler2D uTexture;
        void main() { gl_FragColor = texture2D(uTexture, gl_TexCoord[0].st) * gl_Color; }
        """;

    private OldGlsl() {
    }

    /** 1.30 以上ならそのまま */
    static String translate(String source, boolean vertex) {
        Matcher version = VERSION.matcher(source);
        if (version.find()) {
            if (Integer.parseInt(version.group(1)) >= 130) return source;
            source = version.replaceAll("");
        }
        List<String> extensions = new ArrayList<>();
        Matcher extension = EXTENSION.matcher(source);
        while (extension.find()) extensions.add(extension.group());
        source = extension.replaceAll("");
        Matcher word = WORD.matcher(source);
        var body = new StringBuilder(source.length() + 512);
        while (word.find()) word.appendReplacement(body, Matcher.quoteReplacement(rename(word.group(), vertex)));
        word.appendTail(body);
        // 使わない拡張が無い環境でも通す
        String head = String.join("\n", extensions).replaceAll(":\\s*(require|enable)", ": enable");
        return "#version 150\n" + head + "\n" + SHARED + (vertex ? VERTEX : FRAGMENT) + "#line 1\n"
            + MAIN.matcher(body).replaceAll("void rtmu_main()")
            + "\nvoid main() {\n    rtmu_begin();\n    rtmu_main();\n" + (vertex ? "" : "    rtmu_end();\n") + "}\n";
    }

    private static String rename(String word, boolean vertex) {
        return switch (word) {
            case "attribute" -> "in";
            case "varying" -> vertex ? "out" : "in";
            case "ftransform" -> "rtmu_ftransform";
            case "gl_FragColor" -> "rtmu_FragData[0]";
            // 今もある名前
            case "gl_Position", "gl_PointSize", "gl_VertexID", "gl_InstanceID", "gl_FragCoord", "gl_FrontFacing", "gl_PointCoord", "gl_FragDepth", "gl_ClipDistance" -> word;
            default -> word.startsWith("gl_") ? "rtmu_" + word.substring(3)
                : "rtmu_" + (word.endsWith("EXT") ? word.substring(0, word.length() - 3) : word);
        };
    }
}
