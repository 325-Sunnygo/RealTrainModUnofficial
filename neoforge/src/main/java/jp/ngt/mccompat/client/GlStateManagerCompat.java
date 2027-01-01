package jp.ngt.mccompat.client;

import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GL13Facade;

/** 1.12.2 の GlStateManager */
public final class GlStateManagerCompat {
    private GlStateManagerCompat() {}

    public static void pushMatrix() { GL11Facade.glPushMatrix(); }
    public static void popMatrix() { GL11Facade.glPopMatrix(); }
    public static void pushAttrib() { GL11Facade.glPushAttrib(GL11Facade.GL_ALL_ATTRIB_BITS); }
    public static void popAttrib() { GL11Facade.glPopAttrib(); }

    public static void translate(double x, double y, double z) { GL11Facade.glTranslated(x, y, z); }
    public static void rotate(float angle, float x, float y, float z) { GL11Facade.glRotatef(angle, x, y, z); }
    public static void scale(double x, double y, double z) { GL11Facade.glScaled(x, y, z); }

    public static void color(float r, float g, float b) { GL11Facade.glColor3f(r, g, b); }
    public static void color(float r, float g, float b, float a) { GL11Facade.glColor4f(r, g, b, a); }
    public static void resetColor() { GL11Facade.glColor4f(1.0F, 1.0F, 1.0F, 1.0F); }

    public static void enableBlend() { GL11Facade.glEnable(GL11Facade.GL_BLEND); }
    public static void disableBlend() { GL11Facade.glDisable(GL11Facade.GL_BLEND); }
    public static void blendFunc(int srcFactor, int dstFactor) { GL11Facade.glBlendFunc(srcFactor, dstFactor); }
    public static void tryBlendFuncSeparate(int srcFactor, int dstFactor, int srcFactorAlpha, int dstFactorAlpha) {
        jp.ngt.ngtlib.renderer.LegacyRenderState.current().blendSeparate(srcFactor, dstFactor, srcFactorAlpha, dstFactorAlpha);
    }

    public static void enableLighting() { GL11Facade.glEnable(GL11Facade.GL_LIGHTING); }
    public static void disableLighting() { GL11Facade.glDisable(GL11Facade.GL_LIGHTING); }
    public static void enableDepth() { GL11Facade.glEnable(GL11Facade.GL_DEPTH_TEST); }
    public static void disableDepth() { GL11Facade.glDisable(GL11Facade.GL_DEPTH_TEST); }
    public static void depthMask(boolean flag) { GL11Facade.glDepthMask(flag); }
    public static void depthFunc(int func) { GL11Facade.glDepthFunc(func); }

    public static void enableCull() { GL11Facade.glEnable(GL11Facade.GL_CULL_FACE); }
    public static void disableCull() { GL11Facade.glDisable(GL11Facade.GL_CULL_FACE); }
    public static void cullFace(int mode) { GL11Facade.glCullFace(mode); }
    public static void cullFace(CullFace mode) { if (mode != null) GL11Facade.glCullFace(mode.mode); }

    public static void enableAlpha() { GL11Facade.glEnable(GL11Facade.GL_ALPHA_TEST); }
    public static void disableAlpha() { GL11Facade.glDisable(GL11Facade.GL_ALPHA_TEST); }
    public static void alphaFunc(int func, float ref) { GL11Facade.glAlphaFunc(func, ref); }

    public static void enableTexture2D() { GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D); }
    public static void disableTexture2D() { GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D); }
    public static void bindTexture(int texture) { GL11Facade.glBindTexture(GL11Facade.GL_TEXTURE_2D, texture); }
    public static void shadeModel(int mode) { GL11Facade.glShadeModel(mode); }
    public static void glLineWidth(float width) { GL11Facade.glLineWidth(width); }

    public enum CullFace {
        FRONT(GL11Facade.GL_FRONT),
        BACK(GL11Facade.GL_BACK),
        FRONT_AND_BACK(GL11Facade.GL_FRONT_AND_BACK);
        public final int mode;
        CullFace(int mode) { this.mode = mode; }
        public int getField_187328_d() { return this.mode; }
    }

    public enum LogicOp {
        AND(5377), AND_INVERTED(5380), AND_REVERSE(5378), CLEAR(5376), COPY(5379), COPY_INVERTED(5388), EQUIV(5385), INVERT(5386), NAND(5390), NOOP(5381), NOR(5384), OR(5383),
        OR_INVERTED(5389), OR_REVERSE(5387), SET(5391), XOR(5382);
        public final int opcode;
        LogicOp(int opcode) { this.opcode = opcode; }
        public int getField_187370_q() { return this.opcode; }
    }

    /** 画像の位置の自動計算 */
    public enum TexGen { S, T, R, Q }

    public enum Profile {
        DEFAULT, PLAYER_SKIN, TRANSPARENT_MODEL;
        /** apply, clean */
        public void func_187373_a() { func_187408_a(this); }
        public void func_187374_b() { func_187440_b(this); }
    }

    /** colorLogicOp */
    public static void func_187422_a(LogicOp op) { GL11Facade.glLogicOp(op.opcode); }

    /** enableTexGenCoord, disableTexGenCoord, texGen */
    public static void func_179087_a(TexGen coord) { GL11Facade.glEnable(3168 + coord.ordinal()); }
    public static void func_179100_b(TexGen coord) { GL11Facade.glDisable(3168 + coord.ordinal()); }
    public static void func_179149_a(TexGen coord, int mode) { GL11Facade.glTexGeni(8192 + coord.ordinal(), 9472, mode); }
    public static void func_179105_a(TexGen coord, int name, java.nio.FloatBuffer plane) { GL11Facade.glTexGen(8192 + coord.ordinal(), name, plane); }

    /** quatToGlMatrix */
    public static java.nio.FloatBuffer func_187418_a(java.nio.FloatBuffer out, jp.ngt.mccompat.lwjgl.Quaternion q) {
        new org.joml.Matrix4f().rotation(new org.joml.Quaternionf(q.x, q.y, q.z, q.w)).get(0, out.clear());
        return out;
    }

    /** enableBlendProfile, disableBlendProfile */
    public static void func_187408_a(Profile profile) {
        if (profile != Profile.DEFAULT) {
            GL11Facade.glEnable(GL11Facade.GL_BLEND);
            GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
        }
    }
    public static void func_187440_b(Profile profile) { GL11Facade.glDisable(GL11Facade.GL_BLEND); }

    /** clearColor */
    public static void func_179082_a(float a0, float a1, float a2, float a3) { GL11Facade.glClearColor(a0, a1, a2, a3); }

    /** viewport */
    public static void func_179083_b(int a0, int a1, int a2, int a3) { }

    /** enableLight */
    public static void func_179085_a(int a0) { GL11Facade.glEnable(16384 + a0); }

    /** clear */
    public static void func_179086_m(int a0) { GL11Facade.glClear(a0); }

    /** enablePolygonOffset */
    public static void func_179088_q() { GL11Facade.glEnable(GL11Facade.GL_POLYGON_OFFSET_FILL); }

    /** enableRescaleNormal */
    public static void func_179091_B() { GL11Facade.glEnable(GL11Facade.GL_RESCALE_NORMAL); }

    /** setFog */
    public static void func_179093_d(int a0) { GL11Facade.glFogi(GL11Facade.GL_FOG_MODE, a0); }

    /** setFogDensity */
    public static void func_179095_a(float a0) { GL11Facade.glFogf(GL11Facade.GL_FOG_DENSITY, a0); }

    /** loadIdentity */
    public static void func_179096_D() { GL11Facade.glLoadIdentity(); }

    /** disableRescaleNormal */
    public static void func_179101_C() { GL11Facade.glDisable(GL11Facade.GL_RESCALE_NORMAL); }

    /** setFogStart */
    public static void func_179102_b(float a0) { GL11Facade.glFogf(GL11Facade.GL_FOG_START, a0); }

    /** colorMaterial */
    public static void func_179104_a(int a0, int a1) { GL11Facade.glColorMaterial(a0, a1); }

    /** disableFog */
    public static void func_179106_n() { GL11Facade.glDisable(GL11Facade.GL_FOG); }

    /** enableNormalize */
    public static void func_179108_z() { GL11Facade.glEnable(GL11Facade.GL_NORMALIZE); }

    /** multMatrix */
    public static void func_179110_a(java.nio.FloatBuffer a0) { GL11Facade.glMultMatrix(a0); }

    /** getFloat */
    public static void func_179111_a(int a0, java.nio.FloatBuffer a1) { GL11Facade.glGetFloat(a0, a1); }

    /** disablePolygonOffset */
    public static void func_179113_r() { GL11Facade.glDisable(GL11Facade.GL_POLYGON_OFFSET_FILL); }

    /** enableColorLogic */
    public static void func_179115_u() { GL11Facade.glEnable(GL11Facade.GL_COLOR_LOGIC_OP); }

    /** colorLogicOp */
    public static void func_179116_f(int a0) { }

    /** disableColorMaterial */
    public static void func_179119_h() { GL11Facade.glDisable(GL11Facade.GL_COLOR_MATERIAL); }

    /** disableLight */
    public static void func_179122_b(int a0) { GL11Facade.glDisable(16384 + a0); }

    /** enableFog */
    public static void func_179127_m() { GL11Facade.glEnable(GL11Facade.GL_FOG); }

    /** matrixMode */
    public static void func_179128_n(int a0) { GL11Facade.glMatrixMode(a0); }

    /** ortho */
    public static void func_179130_a(double a0, double a1, double a2, double a3, double a4, double a5) { GL11Facade.glOrtho(a0, a1, a2, a3, a4, a5); }

    /** disableNormalize */
    public static void func_179133_A() { GL11Facade.glDisable(GL11Facade.GL_NORMALIZE); }

    /** disableColorLogic */
    public static void func_179134_v() { GL11Facade.glDisable(GL11Facade.GL_COLOR_LOGIC_OP); }

    /** colorMask */
    public static void func_179135_a(boolean a0, boolean a1, boolean a2, boolean a3) { GL11Facade.glColorMask(a0, a1, a2, a3); }

    /** doPolygonOffset */
    public static void func_179136_a(float a0, float a1) { GL11Facade.glPolygonOffset(a0, a1); }

    /** setActiveTexture */
    public static void func_179138_g(int a0) { GL13Facade.glActiveTexture(a0); }

    /** enableColorMaterial */
    public static void func_179142_g() { GL11Facade.glEnable(GL11Facade.GL_COLOR_MATERIAL); }

    /** generateTexture */
    public static int func_179146_y() { return GL11Facade.glGenTextures(); }

    /** callList */
    public static void func_179148_o(int a0) { GL11Facade.glCallList(a0); }

    /** deleteTexture */
    public static void func_179150_h(int a0) { GL11Facade.glDeleteTextures(a0); }

    /** clearDepth */
    public static void func_179151_a(double a0) { GL11Facade.glClearDepth(a0); }

    /** setFogEnd */
    public static void func_179153_c(float a0) { GL11Facade.glFogf(GL11Facade.GL_FOG_END, a0); }

    /** glGetInteger */
    public static int func_187397_v(int a0) { return GL11Facade.glGetInteger(a0); }

    /** glBlendEquation */
    public static void func_187398_d(int a0) { }

    /** glTexEnvi */
    public static void func_187399_a(int a0, int a1, int a2) { GL11Facade.glTexEnvi(a0, a1, a2); }

    /** glColorPointer */
    public static void func_187400_c(int a0, int a1, int a2, java.nio.ByteBuffer a3) { GL11Facade.glColorPointer(a0, a1 == 5121, a2, a3); }

    /** glFog */
    public static void func_187402_b(int a0, java.nio.FloatBuffer a1) { GL11Facade.glFog(a0, a1); }

    /** glTexParameterf */
    public static void func_187403_b(int a0, int a1, float a2) { GL11Facade.glTexParameterf(a0, a1, a2); }

    /** glTexCoordPointer */
    public static void func_187404_a(int a0, int a1, int a2, java.nio.ByteBuffer a3) { GL11Facade.glTexCoordPointer(a0, a2, a3); }

    /** glTexCoordPointer */
    public static void func_187405_c(int a0, int a1, int a2, int a3) { }

    /** glColorPointer */
    public static void func_187406_e(int a0, int a1, int a2, int a3) { }

    /** glPolygonMode */
    public static void func_187409_d(int a0, int a1) { GL11Facade.glPolygonMode(a0, a1); }

    /** glEnableClientState */
    public static void func_187410_q(int a0) { GL11Facade.glEnableClientState(a0); }

    /** glGetTexLevelParameteri */
    public static int func_187411_c(int a0, int a1, int a2) { return GL11Facade.glGetTexLevelParameteri(a0, a1, a2); }

    /** glFogi */
    public static void func_187412_c(int a0, int a1) { GL11Facade.glFogi(a0, a1); }

    /** glReadPixels */
    public static void func_187413_a(int a0, int a1, int a2, int a3, int a4, int a5, java.nio.IntBuffer a6) { GL11Facade.glReadPixels(a0, a1, a2, a3, a4, a5, a6); }

    /** glTexSubImage2D */
    public static void func_187414_b(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7, java.nio.IntBuffer a8) { GL11Facade.glTexSubImage2D(a0, a1, a2, a3, a4, a5, a6, a7, a8); }

    /** glEndList */
    public static void func_187415_K() { GL11Facade.glEndList(); }

    /** glGetString */
    public static String func_187416_u(int a0) { return GL11Facade.glGetString(a0); }

    /** disableOutlineMode */
    public static void func_187417_n() { }

    /** glTexImage2D */
    public static void func_187419_a(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7, java.nio.IntBuffer a8) { GL11Facade.glTexImage2D(a0, a1, a2, a3, a4, a5, a6, a7, a8); }

    /** glVertexPointer */
    public static void func_187420_d(int a0, int a1, int a2, int a3) { }

    /** glTexParameteri */
    public static void func_187421_b(int a0, int a1, int a2) { GL11Facade.glTexParameteri(a0, a1, a2); }

    /** glNewList */
    public static void func_187423_f(int a0, int a1) { GL11Facade.glNewList(a0, a1); }

    /** glLightModel */
    public static void func_187424_a(int a0, java.nio.FloatBuffer a1) { GL11Facade.glLightModel(a0, a1); }

    /** glPixelStorei */
    public static void func_187425_g(int a0, int a1) { GL11Facade.glPixelStorei(a0, a1); }

    /** glTexCoord2f */
    public static void func_187426_b(float a0, float a1) { GL11Facade.glTexCoord2f(a0, a1); }

    /** glVertexPointer */
    public static void func_187427_b(int a0, int a1, int a2, java.nio.ByteBuffer a3) { GL11Facade.glVertexPointer(a0, a2, a3); }

    /** glDisableClientState */
    public static void func_187429_p(int a0) { GL11Facade.glDisableClientState(a0); }

    /** enableOutlineMode */
    public static void func_187431_e(int a0) { }

    /** glNormal3f */
    public static void func_187432_a(float a0, float a1, float a2) { GL11Facade.glNormal3f(a0, a1, a2); }

    /** glGetTexImage */
    public static void func_187433_a(int a0, int a1, int a2, int a3, java.nio.IntBuffer a4) { GL11Facade.glGetTexImage(a0, a1, a2, a3, a4); }

    /** glGetError */
    public static int func_187434_L() { return GL11Facade.glGetError(); }

    /** glVertex3f */
    public static void func_187435_e(float a0, float a1, float a2) { GL11Facade.glVertex3f(a0, a1, a2); }

    /** glTexEnvf */
    public static void func_187436_a(int a0, int a1, float a2) { GL11Facade.glTexEnvf(a0, a1, a2); }

    /** glEnd */
    public static void func_187437_J() { GL11Facade.glEnd(); }

    /** glLight */
    public static void func_187438_a(int a0, int a1, java.nio.FloatBuffer a2) { GL11Facade.glLight(a0, a1, a2); }

    /** glDrawArrays */
    public static void func_187439_f(int a0, int a1, int a2) { GL11Facade.glDrawArrays(a0, a1, a2); }

    /** glGenLists */
    public static int func_187442_t(int a0) { return GL11Facade.glGenLists(a0); }

    /** glCopyTexSubImage2D */
    public static void func_187443_a(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7) { GL11Facade.glCopyTexSubImage2D(a0, a1, a2, a3, a4, a5, a6, a7); }

    /** glGetInteger */
    public static void func_187445_a(int a0, java.nio.IntBuffer a1) { }

    /** glNormalPointer */
    public static void func_187446_a(int a0, int a1, java.nio.ByteBuffer a2) { GL11Facade.glNormalPointer(a1, a2); }

    /** glBegin */
    public static void func_187447_r(int a0) { GL11Facade.glBegin(a0); }

    /** glTexEnv */
    public static void func_187448_b(int a0, int a1, java.nio.FloatBuffer a2) { GL11Facade.glTexEnv(a0, a1, a2); }

    /** glDeleteLists */
    public static void func_187449_e(int a0, int a1) { GL11Facade.glDeleteLists(a0, a1); }

    public enum SourceFactor {
        CONSTANT_ALPHA(32771), CONSTANT_COLOR(32769), ONE_MINUS_CONSTANT_ALPHA(32772), ONE_MINUS_CONSTANT_COLOR(32770), SRC_ALPHA_SATURATE(776), ONE(1), ZERO(0), SRC_COLOR(768), ONE_MINUS_SRC_COLOR(769), SRC_ALPHA(770), ONE_MINUS_SRC_ALPHA(771), DST_ALPHA(772), ONE_MINUS_DST_ALPHA(773), DST_COLOR(774), ONE_MINUS_DST_COLOR(775);

        /** factor */
        public final int field_187395_p;

        SourceFactor(int value) { this.field_187395_p = value; }
    }

    public enum DestFactor {
        CONSTANT_ALPHA(32771), CONSTANT_COLOR(32769), ONE_MINUS_CONSTANT_ALPHA(32772), ONE_MINUS_CONSTANT_COLOR(32770), ONE(1), ZERO(0), SRC_COLOR(768), ONE_MINUS_SRC_COLOR(769), SRC_ALPHA(770), ONE_MINUS_SRC_ALPHA(771), DST_ALPHA(772), ONE_MINUS_DST_ALPHA(773), DST_COLOR(774), ONE_MINUS_DST_COLOR(775);

        /** factor */
        public final int field_187345_o;

        DestFactor(int value) { this.field_187345_o = value; }
    }

    public enum FogMode {
        LINEAR(9729), EXP(2048), EXP2(2049);

        /** capabilityId */
        public final int field_187351_d;

        FogMode(int value) { this.field_187351_d = value; }
    }

    public static void func_187401_a(SourceFactor source, DestFactor dest) { GL11Facade.glBlendFunc(source.field_187395_p, dest.field_187345_o); }

    public static void func_187428_a(SourceFactor source, DestFactor dest, SourceFactor sourceAlpha, DestFactor destAlpha) {
        tryBlendFuncSeparate(source.field_187395_p, dest.field_187345_o, sourceAlpha.field_187395_p, destAlpha.field_187345_o);
    }

    public static void blendFunc(SourceFactor source, DestFactor dest) { func_187401_a(source, dest); }

    public static void tryBlendFuncSeparate(SourceFactor source, DestFactor dest, SourceFactor sourceAlpha, DestFactor destAlpha) { func_187428_a(source, dest, sourceAlpha, destAlpha); }

    public static void func_187430_a(FogMode mode) { func_179093_d(mode.field_187351_d); }
}
