package jp.ngt.ngtlib.renderer;

/** script GL11 compatibility */
@SuppressWarnings("unused")
public final class GL11Facade {
    // constant (value GL11 )
    public static final int GL_LIGHTING = 0x0B50;
    public static final int GL_BLEND = 0x0BE2;
    public static final int GL_TEXTURE_2D = 0x0DE1;
    public static final int GL_CULL_FACE = 0x0B44;
    public static final int GL_DEPTH_TEST = 0x0B71;
    public static final int GL_SRC_ALPHA = 0x0302;
    public static final int GL_ONE_MINUS_SRC_ALPHA = 0x0303;
    public static final int GL_ONE = 1;
    public static final int GL_ZERO = 0;

    public static final int GL_FRONT=1028, GL_BACK=1029, GL_FRONT_AND_BACK=1032;
    public static final int GL_ALPHA_TEST=0x0BC0, GL_FLAT=7424, GL_SMOOTH=7425;
    public static final int GL_NEVER=512, GL_LESS=513, GL_EQUAL=514, GL_LEQUAL=515,
            GL_GREATER=516, GL_NOTEQUAL=517, GL_GEQUAL=518, GL_ALWAYS=519;
    public static final int GL_CURRENT_BIT=1, GL_POINT_BIT=2, GL_LINE_BIT=4, GL_POLYGON_BIT=8, GL_LIGHTING_BIT=64,
            GL_DEPTH_BUFFER_BIT=256, GL_ENABLE_BIT=8192, GL_COLOR_BUFFER_BIT=16384,
            GL_TEXTURE_BIT=262144, GL_ALL_ATTRIB_BITS=0xFFFFF;

    public static final int GL_POINTS=0, GL_LINES=1, GL_LINE_LOOP=2, GL_LINE_STRIP=3,
            GL_TRIANGLES=4, GL_TRIANGLE_STRIP=5, GL_TRIANGLE_FAN=6, GL_QUADS=7,
            GL_QUAD_STRIP=8, GL_POLYGON=9, GL_FOG=0x0B60;

    public static final int GL_NO_ERROR=0,GL_INVALID_ENUM=0x0500,GL_INVALID_VALUE=0x0501,GL_INVALID_OPERATION=0x0502;
    /** Recorded commands have not reached the driver yet; */
    public static int glGetError() {
        if(GLRecorder.active()!=null)return GL_NO_ERROR;
        try {if(com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread() && org.lwjgl.opengl.GL.getCapabilities()!=null)return org.lwjgl.opengl.GL11.glGetError();}
        catch(IllegalStateException noContext) { /* CPU-only script validation has no driver context. */ }
        return GL_NO_ERROR;
    }

    public static final int GL_MODELVIEW=5888,GL_PROJECTION=5889,GL_TEXTURE=5890,
        GL_MODELVIEW_STACK_DEPTH=2979,GL_PROJECTION_STACK_DEPTH=2980,GL_TEXTURE_STACK_DEPTH=2981,GL_ATTRIB_STACK_DEPTH=2992,
        GL_MATRIX_MODE=2976,GL_MODELVIEW_MATRIX=2982,GL_PROJECTION_MATRIX=2983,GL_TEXTURE_MATRIX=2984,
        GL_CURRENT_COLOR=2816,GL_CURRENT_TEXTURE_COORDS=2819,GL_COLOR_WRITEMASK=3107,
        GL_ALPHA_TEST_FUNC=3009,GL_ALPHA_TEST_REF=3010,GL_DEPTH_FUNC=2932,GL_DEPTH_WRITEMASK=2930,
        GL_TEXTURE_BINDING_2D=32873,GL_TEXTURE_ENV=8960,GL_TEXTURE_ENV_MODE=8704,GL_MODULATE=8448;
    private static LegacyMatrixState matrices() {GLRecorder r=rec();return r==null?MATRICES.get():r.matrices;}
    private static final ThreadLocal<LegacyMatrixState> MATRICES=ThreadLocal.withInitial(()->new GLRecorder().matrices);
    public static void glMatrixMode(int mode) {if(mode!=GL_MODELVIEW&&mode!=GL_PROJECTION&&mode!=GL_TEXTURE)throw new IllegalArgumentException("Invalid matrix mode");matrices().mode=mode;}
    public static void glLoadIdentity() {matrices().load(new org.joml.Matrix4f());}
    public static void glLoadMatrix(java.nio.FloatBuffer values) {float[] matrix=new float[16];for(int i=0;i<16;i++)matrix[i]=values.get(values.position()+i);matrices().load(new org.joml.Matrix4f().set(matrix));}
    public static void glLoadMatrixf(java.nio.FloatBuffer values) {glLoadMatrix(values);}
    public static void glOrtho(double left,double right,double bottom,double top,double near,double far) {matrices().multiply(new org.joml.Matrix4f().setOrtho((float)left,(float)right,(float)bottom,(float)top,(float)near,(float)far));}
    public static void glColorMask(boolean r,boolean g,boolean b,boolean a) {matrices().colorMask=new boolean[]{r,g,b,a};if(rec()!=null)rec().colorMask(r,g,b,a);}
    public static boolean glGetBoolean(int query) {if(query==GL_DEPTH_WRITEMASK){Boolean value=LegacyRenderState.current().snapshot().depthWrite();return value==null||value;}return glIsEnabled(query);}
    public static void glGetBoolean(int query,java.nio.ByteBuffer output) {boolean[] values=query==GL_COLOR_WRITEMASK?matrices().colorMask:new boolean[]{glGetBoolean(query)};for(int i=0;i<values.length;i++)output.put(output.position()+i,(byte)(values[i]?1:0));}
    public static int glGetInteger(int query) {
        var s=LegacyRenderState.current().snapshot();var m=matrices();
        return switch(query) {case GL_MODELVIEW_STACK_DEPTH->m.depth(GL_MODELVIEW);case GL_PROJECTION_STACK_DEPTH->m.depth(GL_PROJECTION);case GL_TEXTURE_STACK_DEPTH->m.depth(GL_TEXTURE);case GL_ATTRIB_STACK_DEPTH->LegacyRenderState.current().attributeDepth();case GL_MATRIX_MODE->m.mode;case 34016->m.activeTexture;
            case GL_TEXTURE_BINDING_2D->m.textureBindings.getOrDefault(m.activeTexture,0);
            case GL_ALPHA_TEST_FUNC->s.alphaFunction()==null?GL_GREATER:s.alphaFunction();
            case GL_DEPTH_FUNC->s.depthFunction()==null?GL_LEQUAL:s.depthFunction();
            case 32969->s.sourceBlend()==null?GL_ONE:s.sourceBlend();case 32968->s.destinationBlend()==null?GL_ZERO:s.destinationBlend();
            case 32971->s.sourceAlphaBlend()==null?GL_ONE:s.sourceAlphaBlend();case 32970->s.destinationAlphaBlend()==null?GL_ZERO:s.destinationAlphaBlend();
            default->throw new IllegalArgumentException("Unsupported integer GL query: "+query);};
    }
    public static float glGetFloat(int query) {if(query==GL_ALPHA_TEST_REF){Float value=LegacyRenderState.current().snapshot().alphaReference();return value==null?0.1F:value;}return glGetInteger(query);}
    public static void glGetFloat(int query,java.nio.FloatBuffer output) {
        float[] values;
        if(query==GL_CURRENT_COLOR)values=LegacyRenderState.current().currentColor();
        else if(query==GL_CURRENT_TEXTURE_COORDS)values=matrices().textureCoords.getOrDefault(matrices().activeTexture,new float[]{0,0,0,1});
        else if(query==GL_MODELVIEW_MATRIX||query==GL_PROJECTION_MATRIX||query==GL_TEXTURE_MATRIX)values=matrices().get(query);
        else values=new float[]{glGetFloat(query)};
        for(int i=0;i<values.length;i++)output.put(output.position()+i,values[i]);
    }
    public static void glTexEnvi(int target,int query,int value) {matrices().textureEnvironments.put(matrices().activeTexture,value);}
    public static int glGetTexEnvi(int target,int query) {return matrices().textureEnvironments.getOrDefault(matrices().activeTexture,GL_MODULATE);}
    public static void glTexCoord4f(double u,double v,double r,double q) {matrices().textureCoords.put(33984,new float[]{(float)u,(float)v,(float)r,(float)q});glTexCoord2f(u/q,v/q);}

    private GL11Facade() {
    }

    private static final ThreadLocal<Boolean> IMMEDIATE=ThreadLocal.withInitial(()->false);
    static void resetImmediate() { if(IMMEDIATE.get()) NGTTessellator.instance.abortDrawing(); IMMEDIATE.remove(); }
    public static void glBegin(int mode) {
        if(IMMEDIATE.get()) throw new IllegalStateException("Nested glBegin");
        var state=LegacyRenderState.current();
        float[] color=state.currentColor(), normal=state.currentNormal(), uv=state.currentUV();
        var tess=NGTTessellator.instance;
        tess.startDrawing(mode); tess.setColorRGBA_F(color[0],color[1],color[2],color[3]);
        tess.setNormal(normal[0],normal[1],normal[2]); tess.setTextureUV(uv[0],uv[1]);
        IMMEDIATE.set(true);
    }
    public static void glEnd() {
        if(!IMMEDIATE.get()) throw new IllegalStateException("glEnd without glBegin");
        try { NGTTessellator.instance.draw(); } finally { IMMEDIATE.remove(); }
    }
    public static void glVertex3f(double x,double y,double z) {
        if(!IMMEDIATE.get()) throw new IllegalStateException("glVertex outside glBegin");
        NGTTessellator.instance.addVertex(x,y,z);
    }
    public static void glVertex3d(double x,double y,double z) { glVertex3f(x,y,z); }
    public static void glVertex2f(double x,double y) { glVertex3f(x,y,0); }
    public static void glVertex2d(double x,double y) { glVertex3f(x,y,0); }
    public static void glTexCoord2f(double u,double v) {
        matrices().textureCoords.put(33984,new float[]{(float)u,(float)v,0,1});
        LegacyRenderState.current().texCoord((float)u,(float)v);
        NGTTessellator.instance.setTextureUV(u,v);
    }
    public static void glTexCoord2d(double u,double v) { glTexCoord2f(u,v); }
    public static void glColor4d(double r,double g,double b,double a) { glColor4f(r,g,b,a); }
    public static void glColor3d(double r,double g,double b) { glColor4f(r,g,b,1); }
    public static void glNormal3d(double x,double y,double z) { glNormal3f(x,y,z); }

    private static GLRecorder rec() {
        return GLRecorder.active();
    }

    /** (GLRecorder) for stack */
    private static final ThreadLocal<Object> FALLBACK_POSE = new ThreadLocal<>();
    /** push count script pop count */
    private static final ThreadLocal<int[]> FALLBACK_DEPTH = ThreadLocal.withInitial(() -> new int[1]);

    /** scriptexecute frontrear call convert */
    public static void setFallbackPose(Object poseStack) {
        FALLBACK_POSE.set(poseStack);
        FALLBACK_DEPTH.get()[0] = 0;
    }

    /** unregister script push return */
    public static void clearFallbackPose() {
        com.mojang.blaze3d.vertex.PoseStack ps = fallback();
        int[] depth = FALLBACK_DEPTH.get();
        if (ps != null) {
            while (depth[0] > 0) {
                ps.popPose();
                depth[0]--;
            }
        }
        depth[0] = 0;
        FALLBACK_POSE.remove();
    }

    private static com.mojang.blaze3d.vertex.PoseStack fallback() {
        Object o = FALLBACK_POSE.get();
        return o instanceof com.mojang.blaze3d.vertex.PoseStack ps ? ps : null;
    }

    /** glPushAttrib / glPopAttrib script renderingstate attribute save… */
    public static void glPushAttrib(int mask) {
        LegacyRenderState.current().push(mask);
    }

    public static void glPopAttrib() {
        LegacyRenderState.current().pop();
    }

    /** glIsEnabled: script set state renderingpath state return */
    public static boolean glIsEnabled(int cap) {
        return cap==GL_TEXTURE_2D?matrices().textureEnabled.getOrDefault(matrices().activeTexture,LegacyRenderState.current().enabled(cap)):LegacyRenderState.current().enabled(cap);
    }

    /** glMultMatrix(FloatBuffer): current */
    public static void glMultMatrix(java.nio.FloatBuffer matrix) {
        GLRecorder r = rec();
        if (r == null || matrix == null) {
            return;
        }
        float[] m = new float[16];
        int pos = matrix.position();
        for (int i = 0; i < 16 && matrix.remaining() > i; i++) {
            m[i] = matrix.get(pos + i);
        }
        if(matrices().mode==GL_MODELVIEW){matrices().current().mul(new org.joml.Matrix4f().set(m));r.multMatrix(m);}else matrices().multiply(new org.joml.Matrix4f().set(m));
    }

    public static void glMultMatrixf(java.nio.FloatBuffer matrix) {
        glMultMatrix(matrix);
    }

    public static void glPushMatrix() {
        GLRecorder r = rec();
        if (r != null) {
            matrices().push();
            return;
        }
        com.mojang.blaze3d.vertex.PoseStack ps = fallback();
        if (ps != null) {
            ps.pushPose();
            FALLBACK_DEPTH.get()[0]++;
        }
    }

    public static void glPopMatrix() {
        GLRecorder r = rec();
        if (r != null) {
            matrices().pop();
            return;
        }
        com.mojang.blaze3d.vertex.PoseStack ps = fallback();
        int[] depth = FALLBACK_DEPTH.get();
        if (ps != null && depth[0] > 0) {
            ps.popPose();
            depth[0]--;
        }
    }

    public static void glTranslatef(double x, double y, double z) {
        GLRecorder r = rec();
        if (r != null) {
            if(matrices().mode==GL_MODELVIEW){matrices().current().translate((float)x,(float)y,(float)z);r.translate((float)x,(float)y,(float)z);}else matrices().multiply(new org.joml.Matrix4f().translation((float)x,(float)y,(float)z));
            return;
        }
        com.mojang.blaze3d.vertex.PoseStack ps = fallback();
        if (ps != null) {
            ps.translate(x, y, z);
        }
    }

    public static void glTranslated(double x, double y, double z) {
        glTranslatef(x, y, z);
    }

    public static void glRotatef(double deg, double x, double y, double z) {
        GLRecorder r = rec();
        if (r != null) {
            if(x*x+y*y+z*z>0){var matrix=new org.joml.Matrix4f().rotation((float)Math.toRadians(deg),new org.joml.Vector3f((float)x,(float)y,(float)z).normalize());if(matrices().mode==GL_MODELVIEW){matrices().current().mul(matrix);r.rotate((float)deg,(float)x,(float)y,(float)z);}else matrices().multiply(matrix);}
            return;
        }
        com.mojang.blaze3d.vertex.PoseStack ps = fallback();
        if (ps != null && deg != 0.0D) {
            ps.mulPose(new org.joml.Quaternionf().rotateAxis(
                (float) Math.toRadians(deg),
                (float) x, (float) y, (float) z));
        }
    }

    public static void glRotated(double deg, double x, double y, double z) {
        glRotatef(deg, x, y, z);
    }

    public static void glScalef(double x, double y, double z) {
        GLRecorder r = rec();
        if (r != null) {
            if(matrices().mode==GL_MODELVIEW){matrices().current().scale((float)x,(float)y,(float)z);r.scale((float)x,(float)y,(float)z);}else matrices().multiply(new org.joml.Matrix4f().scaling((float)x,(float)y,(float)z));
            return;
        }
        com.mojang.blaze3d.vertex.PoseStack ps = fallback();
        if (ps != null) {
            ps.scale((float) x, (float) y, (float) z);
        }
    }

    public static void glScaled(double x, double y, double z) {
        glScalef(x, y, z);
    }

    public static void glColor4f(double r0, double g, double b, double a) {
        GLRecorder r = rec();
        if (r != null) r.color((float) r0, (float) g, (float) b, (float) a);
        else LegacyRenderState.current().color((float)r0,(float)g,(float)b,(float)a);
        if(IMMEDIATE.get()) NGTTessellator.instance.setColorRGBA_F((float)r0,(float)g,(float)b,(float)a);
    }

    public static void glColor3f(double r0, double g, double b) {
        glColor4f(r0, g, b, 1.0D);
    }

    // state rendering save play support RenderType
    public static void glEnable(int cap) {
        if(cap==GL_TEXTURE_2D)matrices().textureEnabled.put(matrices().activeTexture,true);
        if(cap!=GL_TEXTURE_2D || matrices().activeTexture==33984)LegacyRenderState.current().enable(cap, true);
    }

    public static void glDisable(int cap) {
        if(cap==GL_TEXTURE_2D)matrices().textureEnabled.put(matrices().activeTexture,false);
        if(cap!=GL_TEXTURE_2D || matrices().activeTexture==33984)LegacyRenderState.current().enable(cap, false);
    }

    public static void glBlendFunc(int src, int dst) {
        LegacyRenderState.current().blend(src, dst);
    }

    public static void glBindTexture(int target, int tex) {
        matrices().textureBindings.put(matrices().activeTexture,tex);
        if(matrices().activeTexture!=33984)return;
        // mccompat.TextureUtil → texture RL
        GLRecorder r = rec();
        if (r != null) {
            r.bindTexture(jp.ngt.mccompat.TextureUtil.getTexture(tex));
        }
    }

    public static void glLoadName(int name) { GLRecorder recorder=rec(); if(recorder!=null) recorder.loadName(name); }

    public static void glNormal3f(double x, double y, double z) {
        LegacyRenderState.current().normal((float)x,(float)y,(float)z);
        NGTTessellator.instance.setNormal((float) x, (float) y, (float) z);
    }

    public static void glPointSize(double size) { LegacyRenderState.current().pointSize((float)size); }

    public static void glLineWidth(double w) {
        LegacyRenderState.current().lineWidth((float) w);
    }

    public static void glShadeModel(int mode) {
        LegacyRenderState.current().shade(mode);
    }

    public static void glDepthFunc(int function) { LegacyRenderState.current().depthFunction(function); }
    public static void glCullFace(int mode) { LegacyRenderState.current().cullFace(mode); }

    public static void glDepthMask(boolean flag) {
        LegacyRenderState.current().depthWrite(flag);
    }

    public static void glAlphaFunc(int func, double ref) {
        LegacyRenderState.current().alpha(func, (float) ref);
    }

    // ---- ディスプレイリスト
    public static int glGenLists(int range) {
        int first = GLHelper.generateGLList().value;
        for (int i = 1; i < range; i++) GLHelper.generateGLList();
        return first;
    }

    public static void glNewList(int list, int mode) { GLHelper.startCompile(list); }

    public static void glEndList() { GLHelper.endCompile(); }

    public static void glCallList(int list) { GLHelper.callList(list); }

    public static void glCallLists(java.nio.IntBuffer lists) { for (int i = lists.position(); i < lists.limit(); i++) GLHelper.callList(lists.get(i)); }

    public static void glDeleteLists(int list, int range) { for (int i = 0; i < range; i++) GLHelper.deleteGLList(list + i); }

    public static boolean glIsList(int list) { return GLHelper.isGLList(list); }

    // ---- 頂点の別の書き方
    public static void glVertex2i(int x, int y) { glVertex3d(x, y, 0.0D); }

    public static void glVertex3i(int x, int y, int z) { glVertex3d(x, y, z); }

    public static void glVertex4f(double x, double y, double z, double w) { glVertex3d(x / w, y / w, z / w); }

    public static void glVertex4d(double x, double y, double z, double w) { glVertex3d(x / w, y / w, z / w); }

    public static void glVertex4i(int x, int y, int z, int w) { glVertex3d((double) x / w, (double) y / w, (double) z / w); }

    public static void glTexCoord1f(double u) { glTexCoord2d(u, 0.0D); }

    public static void glTexCoord1d(double u) { glTexCoord2d(u, 0.0D); }

    public static void glTexCoord3f(double u, double v, double r) { glTexCoord4f(u, v, r, 1.0D); }

    public static void glTexCoord3d(double u, double v, double r) { glTexCoord4f(u, v, r, 1.0D); }

    public static void glTexCoord4d(double u, double v, double r, double q) { glTexCoord4f(u, v, r, q); }

    public static void glNormal3b(int x, int y, int z) { glNormal3f(x / 127.0D, y / 127.0D, z / 127.0D); }

    public static void glNormal3i(int x, int y, int z) { glNormal3f(x / 2147483647.0D, y / 2147483647.0D, z / 2147483647.0D); }

    public static void glColor3ub(int r, int g, int b) { glColor4ub(r, g, b, 255); }

    public static void glColor4ub(int r, int g, int b, int a) { glColor4f((r & 255) / 255.0D, (g & 255) / 255.0D, (b & 255) / 255.0D, (a & 255) / 255.0D); }

    public static void glColor3b(int r, int g, int b) { glColor4f(r / 127.0D, g / 127.0D, b / 127.0D, 1.0D); }

    public static void glColor4b(int r, int g, int b, int a) { glColor4f(r / 127.0D, g / 127.0D, b / 127.0D, a / 127.0D); }

    public static void glRectf(double x1, double y1, double x2, double y2) { glRectd(x1, y1, x2, y2); }

    public static void glRecti(int x1, int y1, int x2, int y2) { glRectd(x1, y1, x2, y2); }

    public static void glRectd(double x1, double y1, double x2, double y2) {
        glBegin(GL_QUADS);
        glVertex2d(x1, y1);
        glVertex2d(x2, y1);
        glVertex2d(x2, y2);
        glVertex2d(x1, y2);
        glEnd();
    }

    // ---- 頂点配列。glDrawArrays / glDrawElements の時に 1 頂点ずつ書く
    private record Pointer(int size, int stride, java.nio.Buffer data) {
        double get(int vertex, int component) {
            int bytes = this.data instanceof java.nio.DoubleBuffer ? 8 : this.data instanceof java.nio.ByteBuffer ? 1 : 4;
            int index = this.data.position() + vertex * (this.stride == 0 ? this.size : this.stride / bytes) + component;
            if (this.data instanceof java.nio.FloatBuffer floats) return floats.get(index);
            if (this.data instanceof java.nio.DoubleBuffer doubles) return doubles.get(index);
            if (this.data instanceof java.nio.ByteBuffer colors) return (colors.get(index) & 255) / 255.0D;
            return ((java.nio.IntBuffer) this.data).get(index);
        }
    }

    private static final java.util.Map<Integer, Pointer> POINTERS = new java.util.HashMap<>();
    private static final java.util.Set<Integer> CLIENT_STATES = new java.util.HashSet<>();

    public static void glEnableClientState(int state) { CLIENT_STATES.add(state); }

    public static void glDisableClientState(int state) { CLIENT_STATES.remove(state); }

    public static void glVertexPointer(int size, int stride, java.nio.Buffer data) { POINTERS.put(GL_VERTEX_ARRAY, new Pointer(size, stride, data)); }

    public static void glTexCoordPointer(int size, int stride, java.nio.Buffer data) { POINTERS.put(GL_TEXTURE_COORD_ARRAY, new Pointer(size, stride, data)); }

    public static void glNormalPointer(int stride, java.nio.Buffer data) { POINTERS.put(GL_NORMAL_ARRAY, new Pointer(3, stride, data)); }

    public static void glColorPointer(int size, int stride, java.nio.Buffer data) { POINTERS.put(GL_COLOR_ARRAY, new Pointer(size, stride, data)); }

    public static void glColorPointer(int size, boolean unsigned, int stride, java.nio.ByteBuffer data) { glColorPointer(size, stride, data); }

    public static void glArrayElement(int index) {
        Pointer normal = CLIENT_STATES.contains(GL_NORMAL_ARRAY) ? POINTERS.get(GL_NORMAL_ARRAY) : null;
        Pointer color = CLIENT_STATES.contains(GL_COLOR_ARRAY) ? POINTERS.get(GL_COLOR_ARRAY) : null;
        Pointer uv = CLIENT_STATES.contains(GL_TEXTURE_COORD_ARRAY) ? POINTERS.get(GL_TEXTURE_COORD_ARRAY) : null;
        Pointer vertex = CLIENT_STATES.contains(GL_VERTEX_ARRAY) ? POINTERS.get(GL_VERTEX_ARRAY) : null;
        if (normal != null) glNormal3f(normal.get(index, 0), normal.get(index, 1), normal.get(index, 2));
        if (color != null) glColor4f(color.get(index, 0), color.get(index, 1), color.get(index, 2), color.size > 3 ? color.get(index, 3) : 1.0D);
        if (uv != null) glTexCoord2d(uv.get(index, 0), uv.size > 1 ? uv.get(index, 1) : 0.0D);
        if (vertex != null) glVertex3d(vertex.get(index, 0), vertex.get(index, 1), vertex.size > 2 ? vertex.get(index, 2) : 0.0D);
    }

    public static void glDrawArrays(int mode, int first, int count) {
        glBegin(mode);
        for (int i = 0; i < count; i++) glArrayElement(first + i);
        glEnd();
    }

    public static void glDrawElements(int mode, java.nio.Buffer indices) {
        glBegin(mode);
        for (int i = indices.position(); i < indices.limit(); i++) {
            glArrayElement(indices instanceof java.nio.IntBuffer ints ? ints.get(i)
                : indices instanceof java.nio.ShortBuffer shorts ? shorts.get(i) & 65535 : ((java.nio.ByteBuffer) indices).get(i) & 255);
        }
        glEnd();
    }

    // ---- 行列
    public static void glFrustum(double left, double right, double bottom, double top, double near, double far) {
        java.nio.FloatBuffer matrix = java.nio.FloatBuffer.allocate(16);
        new org.joml.Matrix4f().frustum((float) left, (float) right, (float) bottom, (float) top, (float) near, (float) far).get(matrix.array());
        glMultMatrix(matrix);
    }

    // ---- 選択 (当たり判定)
    public static void glPushName(int name) { glLoadName(name); }

    public static void glPopName() { glLoadName(-1); }

    public static void glInitNames() { }

    // ---- 画像
    public static int glGenTextures() { return jp.ngt.mccompat.TextureUtil.func_110996_a(); }

    public static String glGetString(int name) {
        try {
            return com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread() ? org.lwjgl.opengl.GL11.glGetString(name) : "";
        } catch (IllegalStateException noContext) {
            return "";
        }
    }

    public static void glTexEnvf(int target, int query, double value) { glTexEnvi(target, query, (int) value); }

    public static double glGetDouble(int query) { return glGetFloat(query); }

    // ---- 今の描画に効き目の無い状態。呼んでも止まらないようにだけしておく
    public static Object glGetPointer(int a0, int a1) { return null; }

    public static boolean glAreTexturesResident(Object a0, Object a1) { return false; }

    public static boolean glIsTexture(int a0) { return false; }

    public static double glGetTexGend(int a0, int a1) { return 0.0D; }

    public static float glGetTexEnvf(int a0, int a1) { return 0.0F; }

    public static float glGetTexGenf(int a0, int a1) { return 0.0F; }

    public static float glGetTexLevelParameterf(int a0, int a1, int a2) { return 0.0F; }

    public static float glGetTexParameterf(int a0, int a1) { return 0.0F; }

    public static int glGetTexGeni(int a0, int a1) { return 0; }

    public static int glGetTexLevelParameteri(int a0, int a1, int a2) { return 0; }

    public static int glGetTexParameteri(int a0, int a1) { return 0; }

    public static int glRenderMode(int a0) { return 0; }

    public static void glAccum(int a0, double a1) { }

    public static void glBitmap(int a0, int a1, double a2, double a3, double a4, double a5, Object a6) { }

    public static void glBitmap(int a0, int a1, double a2, double a3, double a4, double a5, int a6) { }

    public static void glClear(int a0) { }

    public static void glClearAccum(double a0, double a1, double a2, double a3) { }

    public static void glClearColor(double a0, double a1, double a2, double a3) { }

    public static void glClearDepth(double a0) { }

    public static void glClearStencil(int a0) { }

    public static void glClipPlane(int a0, Object a1) { }

    public static void glColorMaterial(int a0, int a1) { }

    public static void glCopyPixels(int a0, int a1, int a2, int a3, int a4) { }

    public static void glCopyTexImage1D(int a0, int a1, int a2, int a3, int a4, int a5, int a6) { }

    public static void glCopyTexImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7) { }

    public static void glCopyTexSubImage1D(int a0, int a1, int a2, int a3, int a4, int a5) { }

    public static void glCopyTexSubImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7) { }

    public static void glDeleteTextures(Object a0) { }

    public static void glDeleteTextures(int a0) { }

    public static void glDepthRange(double a0, double a1) { }

    public static void glDrawBuffer(int a0) { }

    public static void glDrawPixels(int a0, int a1, int a2, int a3, Object a4) { }

    public static void glDrawPixels(int a0, int a1, int a2, int a3, int a4) { }

    public static void glEdgeFlag(boolean a0) { }

    public static void glEdgeFlagPointer(int a0, Object a1) { }

    public static void glEdgeFlagPointer(int a0, int a1) { }

    public static void glEvalCoord1d(double a0) { }

    public static void glEvalCoord1f(double a0) { }

    public static void glEvalCoord2d(double a0, double a1) { }

    public static void glEvalCoord2f(double a0, double a1) { }

    public static void glEvalMesh1(int a0, int a1, int a2) { }

    public static void glEvalMesh2(int a0, int a1, int a2, int a3, int a4) { }

    public static void glEvalPoint1(int a0) { }

    public static void glEvalPoint2(int a0, int a1) { }

    public static void glFeedbackBuffer(int a0, Object a1) { }

    public static void glFinish() { }

    public static void glFlush() { }

    public static void glFog(int a0, Object a1) { }

    public static void glFogf(int a0, double a1) { }

    public static void glFogi(int a0, int a1) { }

    public static void glFrontFace(int a0) { }

    public static void glGetClipPlane(int a0, Object a1) { }

    public static void glGetLight(int a0, int a1, Object a2) { }

    public static void glGetMap(int a0, int a1, Object a2) { }

    public static void glGetMaterial(int a0, int a1, Object a2) { }

    public static void glGetPixelMap(int a0, Object a1) { }

    public static void glGetPixelMapfv(int a0, int a1) { }

    public static void glGetPixelMapu(int a0, Object a1) { }

    public static void glGetPixelMapuiv(int a0, int a1) { }

    public static void glGetPixelMapusv(int a0, int a1) { }

    public static void glGetPolygonStipple(Object a0) { }

    public static void glGetPolygonStipple(int a0) { }

    public static void glGetTexEnv(int a0, int a1, Object a2) { }

    public static void glGetTexGen(int a0, int a1, Object a2) { }

    public static void glGetTexImage(int a0, int a1, int a2, int a3, Object a4) { }

    public static void glGetTexImage(int a0, int a1, int a2, int a3, int a4) { }

    public static void glGetTexLevelParameter(int a0, int a1, int a2, Object a3) { }

    public static void glGetTexParameter(int a0, int a1, Object a2) { }

    public static void glHint(int a0, int a1) { }

    public static void glInterleavedArrays(int a0, int a1, Object a2) { }

    public static void glInterleavedArrays(int a0, int a1, int a2) { }

    public static void glLight(int a0, int a1, Object a2) { }

    public static void glLightModel(int a0, Object a1) { }

    public static void glLightModelf(int a0, double a1) { }

    public static void glLightModeli(int a0, int a1) { }

    public static void glLightf(int a0, int a1, double a2) { }

    public static void glLighti(int a0, int a1, int a2) { }

    public static void glLineStipple(int a0, int a1) { }

    public static void glListBase(int a0) { }

    public static void glLogicOp(int a0) { }

    public static void glMap1d(int a0, double a1, double a2, int a3, int a4, Object a5) { }

    public static void glMap1f(int a0, double a1, double a2, int a3, int a4, Object a5) { }

    public static void glMap2d(int a0, double a1, double a2, int a3, int a4, double a5, double a6, int a7, int a8, Object a9) { }

    public static void glMap2f(int a0, double a1, double a2, int a3, int a4, double a5, double a6, int a7, int a8, Object a9) { }

    public static void glMapGrid1d(int a0, double a1, double a2) { }

    public static void glMapGrid1f(int a0, double a1, double a2) { }

    public static void glMapGrid2d(int a0, double a1, double a2, int a3, double a4, double a5) { }

    public static void glMapGrid2f(int a0, double a1, double a2, int a3, double a4, double a5) { }

    public static void glMaterial(int a0, int a1, Object a2) { }

    public static void glMaterialf(int a0, int a1, double a2) { }

    public static void glMateriali(int a0, int a1, int a2) { }

    public static void glPassThrough(double a0) { }

    public static void glPixelMap(int a0, Object a1) { }

    public static void glPixelMapfv(int a0, int a1, int a2) { }

    public static void glPixelMapu(int a0, Object a1) { }

    public static void glPixelMapuiv(int a0, int a1, int a2) { }

    public static void glPixelMapusv(int a0, int a1, int a2) { }

    public static void glPixelStoref(int a0, double a1) { }

    public static void glPixelStorei(int a0, int a1) { }

    public static void glPixelTransferf(int a0, double a1) { }

    public static void glPixelTransferi(int a0, int a1) { }

    public static void glPixelZoom(double a0, double a1) { }

    public static void glPolygonMode(int a0, int a1) { }

    public static void glPolygonOffset(double a0, double a1) { }

    public static void glPolygonStipple(Object a0) { }

    public static void glPolygonStipple(int a0) { }

    public static void glPopClientAttrib() { }

    public static void glPrioritizeTextures(Object a0, Object a1) { }

    public static void glPushClientAttrib(int a0) { }

    public static void glRasterPos2d(double a0, double a1) { }

    public static void glRasterPos2f(double a0, double a1) { }

    public static void glRasterPos2i(int a0, int a1) { }

    public static void glRasterPos3d(double a0, double a1, double a2) { }

    public static void glRasterPos3f(double a0, double a1, double a2) { }

    public static void glRasterPos3i(int a0, int a1, int a2) { }

    public static void glRasterPos4d(double a0, double a1, double a2, double a3) { }

    public static void glRasterPos4f(double a0, double a1, double a2, double a3) { }

    public static void glRasterPos4i(int a0, int a1, int a2, int a3) { }

    public static void glReadBuffer(int a0) { }

    public static void glReadPixels(int a0, int a1, int a2, int a3, int a4, int a5, Object a6) { }

    public static void glReadPixels(int a0, int a1, int a2, int a3, int a4, int a5, int a6) { }

    public static void glScissor(int a0, int a1, int a2, int a3) { }

    public static void glSelectBuffer(Object a0) { }

    public static void glStencilFunc(int a0, int a1, int a2) { }

    public static void glStencilMask(int a0) { }

    public static void glStencilOp(int a0, int a1, int a2) { }

    public static void glTexEnv(int a0, int a1, Object a2) { }

    public static void glTexGen(int a0, int a1, Object a2) { }

    public static void glTexGend(int a0, int a1, double a2) { }

    public static void glTexGenf(int a0, int a1, double a2) { }

    public static void glTexGeni(int a0, int a1, int a2) { }

    public static void glTexImage1D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, Object a7) { }

    public static void glTexImage1D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7) { }

    public static void glTexImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7, Object a8) { }

    public static void glTexImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7, int a8) { }

    public static void glTexParameter(int a0, int a1, Object a2) { }

    public static void glTexParameterf(int a0, int a1, double a2) { }

    public static void glTexParameteri(int a0, int a1, int a2) { }

    public static void glTexSubImage1D(int a0, int a1, int a2, int a3, int a4, int a5, Object a6) { }

    public static void glTexSubImage1D(int a0, int a1, int a2, int a3, int a4, int a5, int a6) { }

    public static void glTexSubImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7, Object a8) { }

    public static void glTexSubImage2D(int a0, int a1, int a2, int a3, int a4, int a5, int a6, int a7, int a8) { }

    public static void glViewport(int a0, int a1, int a2, int a3) { }

    // ---- 残りの定数 (GL11 / GL12)
    public static final int GL_ACCUM = 256, GL_LOAD = 257, GL_RETURN = 258, GL_MULT = 259;
    public static final int GL_ADD = 260, GL_POLYGON_STIPPLE_BIT = 16, GL_PIXEL_MODE_BIT = 32, GL_FOG_BIT = 128;
    public static final int GL_ACCUM_BUFFER_BIT = 512, GL_STENCIL_BUFFER_BIT = 1024, GL_VIEWPORT_BIT = 2048, GL_TRANSFORM_BIT = 4096;
    public static final int GL_HINT_BIT = 32768, GL_EVAL_BIT = 65536, GL_LIST_BIT = 131072, GL_SCISSOR_BIT = 524288;
    public static final int GL_SRC_COLOR = 768, GL_ONE_MINUS_SRC_COLOR = 769, GL_DST_ALPHA = 772, GL_ONE_MINUS_DST_ALPHA = 773;
    public static final int GL_DST_COLOR = 774, GL_ONE_MINUS_DST_COLOR = 775, GL_SRC_ALPHA_SATURATE = 776, GL_CONSTANT_COLOR = 32769;
    public static final int GL_ONE_MINUS_CONSTANT_COLOR = 32770, GL_CONSTANT_ALPHA = 32771, GL_ONE_MINUS_CONSTANT_ALPHA = 32772, GL_TRUE = 1;
    public static final int GL_FALSE = 0, GL_CLIP_PLANE0 = 12288, GL_CLIP_PLANE1 = 12289, GL_CLIP_PLANE2 = 12290;
    public static final int GL_CLIP_PLANE3 = 12291, GL_CLIP_PLANE4 = 12292, GL_CLIP_PLANE5 = 12293, GL_BYTE = 5120;
    public static final int GL_UNSIGNED_BYTE = 5121, GL_SHORT = 5122, GL_UNSIGNED_SHORT = 5123, GL_INT = 5124;
    public static final int GL_UNSIGNED_INT = 5125, GL_FLOAT = 5126, GL_2_BYTES = 5127, GL_3_BYTES = 5128;
    public static final int GL_4_BYTES = 5129, GL_DOUBLE = 5130, GL_NONE = 0, GL_FRONT_LEFT = 1024;
    public static final int GL_FRONT_RIGHT = 1025, GL_BACK_LEFT = 1026, GL_BACK_RIGHT = 1027, GL_LEFT = 1030;
    public static final int GL_RIGHT = 1031, GL_AUX0 = 1033, GL_AUX1 = 1034, GL_AUX2 = 1035;
    public static final int GL_AUX3 = 1036, GL_STACK_OVERFLOW = 1283, GL_STACK_UNDERFLOW = 1284, GL_OUT_OF_MEMORY = 1285;
    public static final int GL_2D = 1536, GL_3D = 1537, GL_3D_COLOR = 1538, GL_3D_COLOR_TEXTURE = 1539;
    public static final int GL_4D_COLOR_TEXTURE = 1540, GL_PASS_THROUGH_TOKEN = 1792, GL_POINT_TOKEN = 1793, GL_LINE_TOKEN = 1794;
    public static final int GL_POLYGON_TOKEN = 1795, GL_BITMAP_TOKEN = 1796, GL_DRAW_PIXEL_TOKEN = 1797, GL_COPY_PIXEL_TOKEN = 1798;
    public static final int GL_LINE_RESET_TOKEN = 1799, GL_EXP = 2048, GL_EXP2 = 2049, GL_CW = 2304;
    public static final int GL_CCW = 2305, GL_COEFF = 2560, GL_ORDER = 2561, GL_DOMAIN = 2562;
    public static final int GL_CURRENT_INDEX = 2817, GL_CURRENT_NORMAL = 2818, GL_CURRENT_RASTER_COLOR = 2820, GL_CURRENT_RASTER_INDEX = 2821;
    public static final int GL_CURRENT_RASTER_TEXTURE_COORDS = 2822, GL_CURRENT_RASTER_POSITION = 2823, GL_CURRENT_RASTER_POSITION_VALID = 2824, GL_CURRENT_RASTER_DISTANCE = 2825;
    public static final int GL_POINT_SMOOTH = 2832, GL_POINT_SIZE = 2833, GL_POINT_SIZE_RANGE = 2834, GL_POINT_SIZE_GRANULARITY = 2835;
    public static final int GL_LINE_SMOOTH = 2848, GL_LINE_WIDTH = 2849, GL_LINE_WIDTH_RANGE = 2850, GL_LINE_WIDTH_GRANULARITY = 2851;
    public static final int GL_LINE_STIPPLE = 2852, GL_LINE_STIPPLE_PATTERN = 2853, GL_LINE_STIPPLE_REPEAT = 2854, GL_LIST_MODE = 2864;
    public static final int GL_MAX_LIST_NESTING = 2865, GL_LIST_BASE = 2866, GL_LIST_INDEX = 2867, GL_POLYGON_MODE = 2880;
    public static final int GL_POLYGON_SMOOTH = 2881, GL_POLYGON_STIPPLE = 2882, GL_EDGE_FLAG = 2883, GL_CULL_FACE_MODE = 2885;
    public static final int GL_FRONT_FACE = 2886, GL_LIGHT_MODEL_LOCAL_VIEWER = 2897, GL_LIGHT_MODEL_TWO_SIDE = 2898, GL_LIGHT_MODEL_AMBIENT = 2899;
    public static final int GL_SHADE_MODEL = 2900, GL_COLOR_MATERIAL_FACE = 2901, GL_COLOR_MATERIAL_PARAMETER = 2902, GL_COLOR_MATERIAL = 2903;
    public static final int GL_FOG_INDEX = 2913, GL_FOG_DENSITY = 2914, GL_FOG_START = 2915, GL_FOG_END = 2916;
    public static final int GL_FOG_MODE = 2917, GL_FOG_COLOR = 2918, GL_DEPTH_RANGE = 2928, GL_DEPTH_CLEAR_VALUE = 2931;
    public static final int GL_ACCUM_CLEAR_VALUE = 2944, GL_STENCIL_TEST = 2960, GL_STENCIL_CLEAR_VALUE = 2961, GL_STENCIL_FUNC = 2962;
    public static final int GL_STENCIL_VALUE_MASK = 2963, GL_STENCIL_FAIL = 2964, GL_STENCIL_PASS_DEPTH_FAIL = 2965, GL_STENCIL_PASS_DEPTH_PASS = 2966;
    public static final int GL_STENCIL_REF = 2967, GL_STENCIL_WRITEMASK = 2968, GL_NORMALIZE = 2977, GL_VIEWPORT = 2978;
    public static final int GL_CLIENT_ATTRIB_STACK_DEPTH = 2993, GL_DITHER = 3024, GL_BLEND_DST = 3040, GL_BLEND_SRC = 3041;
    public static final int GL_LOGIC_OP_MODE = 3056, GL_INDEX_LOGIC_OP = 3057, GL_COLOR_LOGIC_OP = 3058, GL_AUX_BUFFERS = 3072;
    public static final int GL_DRAW_BUFFER = 3073, GL_READ_BUFFER = 3074, GL_SCISSOR_BOX = 3088, GL_SCISSOR_TEST = 3089;
    public static final int GL_INDEX_CLEAR_VALUE = 3104, GL_INDEX_WRITEMASK = 3105, GL_COLOR_CLEAR_VALUE = 3106, GL_INDEX_MODE = 3120;
    public static final int GL_RGBA_MODE = 3121, GL_DOUBLEBUFFER = 3122, GL_STEREO = 3123, GL_RENDER_MODE = 3136;
    public static final int GL_PERSPECTIVE_CORRECTION_HINT = 3152, GL_POINT_SMOOTH_HINT = 3153, GL_LINE_SMOOTH_HINT = 3154, GL_POLYGON_SMOOTH_HINT = 3155;
    public static final int GL_FOG_HINT = 3156, GL_TEXTURE_GEN_S = 3168, GL_TEXTURE_GEN_T = 3169, GL_TEXTURE_GEN_R = 3170;
    public static final int GL_TEXTURE_GEN_Q = 3171, GL_PIXEL_MAP_I_TO_I = 3184, GL_PIXEL_MAP_S_TO_S = 3185, GL_PIXEL_MAP_I_TO_R = 3186;
    public static final int GL_PIXEL_MAP_I_TO_G = 3187, GL_PIXEL_MAP_I_TO_B = 3188, GL_PIXEL_MAP_I_TO_A = 3189, GL_PIXEL_MAP_R_TO_R = 3190;
    public static final int GL_PIXEL_MAP_G_TO_G = 3191, GL_PIXEL_MAP_B_TO_B = 3192, GL_PIXEL_MAP_A_TO_A = 3193, GL_PIXEL_MAP_I_TO_I_SIZE = 3248;
    public static final int GL_PIXEL_MAP_S_TO_S_SIZE = 3249, GL_PIXEL_MAP_I_TO_R_SIZE = 3250, GL_PIXEL_MAP_I_TO_G_SIZE = 3251, GL_PIXEL_MAP_I_TO_B_SIZE = 3252;
    public static final int GL_PIXEL_MAP_I_TO_A_SIZE = 3253, GL_PIXEL_MAP_R_TO_R_SIZE = 3254, GL_PIXEL_MAP_G_TO_G_SIZE = 3255, GL_PIXEL_MAP_B_TO_B_SIZE = 3256;
    public static final int GL_PIXEL_MAP_A_TO_A_SIZE = 3257, GL_UNPACK_SWAP_BYTES = 3312, GL_UNPACK_LSB_FIRST = 3313, GL_UNPACK_ROW_LENGTH = 3314;
    public static final int GL_UNPACK_SKIP_ROWS = 3315, GL_UNPACK_SKIP_PIXELS = 3316, GL_UNPACK_ALIGNMENT = 3317, GL_PACK_SWAP_BYTES = 3328;
    public static final int GL_PACK_LSB_FIRST = 3329, GL_PACK_ROW_LENGTH = 3330, GL_PACK_SKIP_ROWS = 3331, GL_PACK_SKIP_PIXELS = 3332;
    public static final int GL_PACK_ALIGNMENT = 3333, GL_MAP_COLOR = 3344, GL_MAP_STENCIL = 3345, GL_INDEX_SHIFT = 3346;
    public static final int GL_INDEX_OFFSET = 3347, GL_RED_SCALE = 3348, GL_RED_BIAS = 3349, GL_ZOOM_X = 3350;
    public static final int GL_ZOOM_Y = 3351, GL_GREEN_SCALE = 3352, GL_GREEN_BIAS = 3353, GL_BLUE_SCALE = 3354;
    public static final int GL_BLUE_BIAS = 3355, GL_ALPHA_SCALE = 3356, GL_ALPHA_BIAS = 3357, GL_DEPTH_SCALE = 3358;
    public static final int GL_DEPTH_BIAS = 3359, GL_MAX_EVAL_ORDER = 3376, GL_MAX_LIGHTS = 3377, GL_MAX_CLIP_PLANES = 3378;
    public static final int GL_MAX_TEXTURE_SIZE = 3379, GL_MAX_PIXEL_MAP_TABLE = 3380, GL_MAX_ATTRIB_STACK_DEPTH = 3381, GL_MAX_MODELVIEW_STACK_DEPTH = 3382;
    public static final int GL_MAX_NAME_STACK_DEPTH = 3383, GL_MAX_PROJECTION_STACK_DEPTH = 3384, GL_MAX_TEXTURE_STACK_DEPTH = 3385, GL_MAX_VIEWPORT_DIMS = 3386;
    public static final int GL_MAX_CLIENT_ATTRIB_STACK_DEPTH = 3387, GL_SUBPIXEL_BITS = 3408, GL_INDEX_BITS = 3409, GL_RED_BITS = 3410;
    public static final int GL_GREEN_BITS = 3411, GL_BLUE_BITS = 3412, GL_ALPHA_BITS = 3413, GL_DEPTH_BITS = 3414;
    public static final int GL_STENCIL_BITS = 3415, GL_ACCUM_RED_BITS = 3416, GL_ACCUM_GREEN_BITS = 3417, GL_ACCUM_BLUE_BITS = 3418;
    public static final int GL_ACCUM_ALPHA_BITS = 3419, GL_NAME_STACK_DEPTH = 3440, GL_AUTO_NORMAL = 3456, GL_MAP1_COLOR_4 = 3472;
    public static final int GL_MAP1_INDEX = 3473, GL_MAP1_NORMAL = 3474, GL_MAP1_TEXTURE_COORD_1 = 3475, GL_MAP1_TEXTURE_COORD_2 = 3476;
    public static final int GL_MAP1_TEXTURE_COORD_3 = 3477, GL_MAP1_TEXTURE_COORD_4 = 3478, GL_MAP1_VERTEX_3 = 3479, GL_MAP1_VERTEX_4 = 3480;
    public static final int GL_MAP2_COLOR_4 = 3504, GL_MAP2_INDEX = 3505, GL_MAP2_NORMAL = 3506, GL_MAP2_TEXTURE_COORD_1 = 3507;
    public static final int GL_MAP2_TEXTURE_COORD_2 = 3508, GL_MAP2_TEXTURE_COORD_3 = 3509, GL_MAP2_TEXTURE_COORD_4 = 3510, GL_MAP2_VERTEX_3 = 3511;
    public static final int GL_MAP2_VERTEX_4 = 3512, GL_MAP1_GRID_DOMAIN = 3536, GL_MAP1_GRID_SEGMENTS = 3537, GL_MAP2_GRID_DOMAIN = 3538;
    public static final int GL_MAP2_GRID_SEGMENTS = 3539, GL_TEXTURE_1D = 3552, GL_FEEDBACK_BUFFER_POINTER = 3568, GL_FEEDBACK_BUFFER_SIZE = 3569;
    public static final int GL_FEEDBACK_BUFFER_TYPE = 3570, GL_SELECTION_BUFFER_POINTER = 3571, GL_SELECTION_BUFFER_SIZE = 3572, GL_TEXTURE_WIDTH = 4096;
    public static final int GL_TEXTURE_HEIGHT = 4097, GL_TEXTURE_INTERNAL_FORMAT = 4099, GL_TEXTURE_BORDER_COLOR = 4100, GL_TEXTURE_BORDER = 4101;
    public static final int GL_DONT_CARE = 4352, GL_FASTEST = 4353, GL_NICEST = 4354, GL_LIGHT0 = 16384;
    public static final int GL_LIGHT1 = 16385, GL_LIGHT2 = 16386, GL_LIGHT3 = 16387, GL_LIGHT4 = 16388;
    public static final int GL_LIGHT5 = 16389, GL_LIGHT6 = 16390, GL_LIGHT7 = 16391, GL_AMBIENT = 4608;
    public static final int GL_DIFFUSE = 4609, GL_SPECULAR = 4610, GL_POSITION = 4611, GL_SPOT_DIRECTION = 4612;
    public static final int GL_SPOT_EXPONENT = 4613, GL_SPOT_CUTOFF = 4614, GL_CONSTANT_ATTENUATION = 4615, GL_LINEAR_ATTENUATION = 4616;
    public static final int GL_QUADRATIC_ATTENUATION = 4617, GL_COMPILE = 4864, GL_COMPILE_AND_EXECUTE = 4865, GL_CLEAR = 5376;
    public static final int GL_AND = 5377, GL_AND_REVERSE = 5378, GL_COPY = 5379, GL_AND_INVERTED = 5380;
    public static final int GL_NOOP = 5381, GL_XOR = 5382, GL_OR = 5383, GL_NOR = 5384;
    public static final int GL_EQUIV = 5385, GL_INVERT = 5386, GL_OR_REVERSE = 5387, GL_COPY_INVERTED = 5388;
    public static final int GL_OR_INVERTED = 5389, GL_NAND = 5390, GL_SET = 5391, GL_EMISSION = 5632;
    public static final int GL_SHININESS = 5633, GL_AMBIENT_AND_DIFFUSE = 5634, GL_COLOR_INDEXES = 5635, GL_COLOR = 6144;
    public static final int GL_DEPTH = 6145, GL_STENCIL = 6146, GL_COLOR_INDEX = 6400, GL_STENCIL_INDEX = 6401;
    public static final int GL_DEPTH_COMPONENT = 6402, GL_RED = 6403, GL_GREEN = 6404, GL_BLUE = 6405;
    public static final int GL_ALPHA = 6406, GL_RGB = 6407, GL_RGBA = 6408, GL_LUMINANCE = 6409;
    public static final int GL_LUMINANCE_ALPHA = 6410, GL_BITMAP = 6656, GL_POINT = 6912, GL_LINE = 6913;
    public static final int GL_FILL = 6914, GL_RENDER = 7168, GL_FEEDBACK = 7169, GL_SELECT = 7170;
    public static final int GL_KEEP = 7680, GL_REPLACE = 7681, GL_INCR = 7682, GL_DECR = 7683;
    public static final int GL_VENDOR = 7936, GL_RENDERER = 7937, GL_VERSION = 7938, GL_EXTENSIONS = 7939;
    public static final int GL_S = 8192, GL_T = 8193, GL_R = 8194, GL_Q = 8195;
    public static final int GL_DECAL = 8449, GL_TEXTURE_ENV_COLOR = 8705, GL_EYE_LINEAR = 9216, GL_OBJECT_LINEAR = 9217;
    public static final int GL_SPHERE_MAP = 9218, GL_TEXTURE_GEN_MODE = 9472, GL_OBJECT_PLANE = 9473, GL_EYE_PLANE = 9474;
    public static final int GL_NEAREST = 9728, GL_LINEAR = 9729, GL_NEAREST_MIPMAP_NEAREST = 9984, GL_LINEAR_MIPMAP_NEAREST = 9985;
    public static final int GL_NEAREST_MIPMAP_LINEAR = 9986, GL_LINEAR_MIPMAP_LINEAR = 9987, GL_TEXTURE_MAG_FILTER = 10240, GL_TEXTURE_MIN_FILTER = 10241;
    public static final int GL_TEXTURE_WRAP_S = 10242, GL_TEXTURE_WRAP_T = 10243, GL_CLAMP = 10496, GL_REPEAT = 10497;
    public static final int GL_CLIENT_PIXEL_STORE_BIT = 1, GL_CLIENT_VERTEX_ARRAY_BIT = 2, GL_ALL_CLIENT_ATTRIB_BITS = -1, GL_POLYGON_OFFSET_FACTOR = 32824;
    public static final int GL_POLYGON_OFFSET_UNITS = 10752, GL_POLYGON_OFFSET_POINT = 10753, GL_POLYGON_OFFSET_LINE = 10754, GL_POLYGON_OFFSET_FILL = 32823;
    public static final int GL_ALPHA4 = 32827, GL_ALPHA8 = 32828, GL_ALPHA12 = 32829, GL_ALPHA16 = 32830;
    public static final int GL_LUMINANCE4 = 32831, GL_LUMINANCE8 = 32832, GL_LUMINANCE12 = 32833, GL_LUMINANCE16 = 32834;
    public static final int GL_LUMINANCE4_ALPHA4 = 32835, GL_LUMINANCE6_ALPHA2 = 32836, GL_LUMINANCE8_ALPHA8 = 32837, GL_LUMINANCE12_ALPHA4 = 32838;
    public static final int GL_LUMINANCE12_ALPHA12 = 32839, GL_LUMINANCE16_ALPHA16 = 32840, GL_INTENSITY = 32841, GL_INTENSITY4 = 32842;
    public static final int GL_INTENSITY8 = 32843, GL_INTENSITY12 = 32844, GL_INTENSITY16 = 32845, GL_R3_G3_B2 = 10768;
    public static final int GL_RGB4 = 32847, GL_RGB5 = 32848, GL_RGB8 = 32849, GL_RGB10 = 32850;
    public static final int GL_RGB12 = 32851, GL_RGB16 = 32852, GL_RGBA2 = 32853, GL_RGBA4 = 32854;
    public static final int GL_RGB5_A1 = 32855, GL_RGBA8 = 32856, GL_RGB10_A2 = 32857, GL_RGBA12 = 32858;
    public static final int GL_RGBA16 = 32859, GL_TEXTURE_RED_SIZE = 32860, GL_TEXTURE_GREEN_SIZE = 32861, GL_TEXTURE_BLUE_SIZE = 32862;
    public static final int GL_TEXTURE_ALPHA_SIZE = 32863, GL_TEXTURE_LUMINANCE_SIZE = 32864, GL_TEXTURE_INTENSITY_SIZE = 32865, GL_PROXY_TEXTURE_1D = 32867;
    public static final int GL_PROXY_TEXTURE_2D = 32868, GL_TEXTURE_PRIORITY = 32870, GL_TEXTURE_RESIDENT = 32871, GL_TEXTURE_BINDING_1D = 32872;
    public static final int GL_VERTEX_ARRAY = 32884, GL_NORMAL_ARRAY = 32885, GL_COLOR_ARRAY = 32886, GL_INDEX_ARRAY = 32887;
    public static final int GL_TEXTURE_COORD_ARRAY = 32888, GL_EDGE_FLAG_ARRAY = 32889, GL_VERTEX_ARRAY_SIZE = 32890, GL_VERTEX_ARRAY_TYPE = 32891;
    public static final int GL_VERTEX_ARRAY_STRIDE = 32892, GL_NORMAL_ARRAY_TYPE = 32894, GL_NORMAL_ARRAY_STRIDE = 32895, GL_COLOR_ARRAY_SIZE = 32897;
    public static final int GL_COLOR_ARRAY_TYPE = 32898, GL_COLOR_ARRAY_STRIDE = 32899, GL_INDEX_ARRAY_TYPE = 32901, GL_INDEX_ARRAY_STRIDE = 32902;
    public static final int GL_TEXTURE_COORD_ARRAY_SIZE = 32904, GL_TEXTURE_COORD_ARRAY_TYPE = 32905, GL_TEXTURE_COORD_ARRAY_STRIDE = 32906, GL_EDGE_FLAG_ARRAY_STRIDE = 32908;
    public static final int GL_VERTEX_ARRAY_POINTER = 32910, GL_NORMAL_ARRAY_POINTER = 32911, GL_COLOR_ARRAY_POINTER = 32912, GL_INDEX_ARRAY_POINTER = 32913;
    public static final int GL_TEXTURE_COORD_ARRAY_POINTER = 32914, GL_EDGE_FLAG_ARRAY_POINTER = 32915, GL_V2F = 10784, GL_V3F = 10785;
    public static final int GL_C4UB_V2F = 10786, GL_C4UB_V3F = 10787, GL_C3F_V3F = 10788, GL_N3F_V3F = 10789;
    public static final int GL_C4F_N3F_V3F = 10790, GL_T2F_V3F = 10791, GL_T4F_V4F = 10792, GL_T2F_C4UB_V3F = 10793;
    public static final int GL_T2F_C3F_V3F = 10794, GL_T2F_N3F_V3F = 10795, GL_T2F_C4F_N3F_V3F = 10796, GL_T4F_C4F_N3F_V4F = 10797;
    public static final int GL_LOGIC_OP = 3057, GL_TEXTURE_COMPONENTS = 4099, GL_TEXTURE_BINDING_3D = 32874, GL_PACK_SKIP_IMAGES = 32875;
    public static final int GL_PACK_IMAGE_HEIGHT = 32876, GL_UNPACK_SKIP_IMAGES = 32877, GL_UNPACK_IMAGE_HEIGHT = 32878, GL_TEXTURE_3D = 32879;
    public static final int GL_PROXY_TEXTURE_3D = 32880, GL_TEXTURE_DEPTH = 32881, GL_TEXTURE_WRAP_R = 32882, GL_MAX_3D_TEXTURE_SIZE = 32883;
    public static final int GL_BGR = 32992, GL_BGRA = 32993, GL_UNSIGNED_BYTE_3_3_2 = 32818, GL_UNSIGNED_BYTE_2_3_3_REV = 33634;
    public static final int GL_UNSIGNED_SHORT_5_6_5 = 33635, GL_UNSIGNED_SHORT_5_6_5_REV = 33636, GL_UNSIGNED_SHORT_4_4_4_4 = 32819, GL_UNSIGNED_SHORT_4_4_4_4_REV = 33637;
    public static final int GL_UNSIGNED_SHORT_5_5_5_1 = 32820, GL_UNSIGNED_SHORT_1_5_5_5_REV = 33638, GL_UNSIGNED_INT_8_8_8_8 = 32821, GL_UNSIGNED_INT_8_8_8_8_REV = 33639;
    public static final int GL_UNSIGNED_INT_10_10_10_2 = 32822, GL_UNSIGNED_INT_2_10_10_10_REV = 33640, GL_RESCALE_NORMAL = 32826, GL_LIGHT_MODEL_COLOR_CONTROL = 33272;
    public static final int GL_SINGLE_COLOR = 33273, GL_SEPARATE_SPECULAR_COLOR = 33274, GL_CLAMP_TO_EDGE = 33071, GL_TEXTURE_MIN_LOD = 33082;
    public static final int GL_TEXTURE_MAX_LOD = 33083, GL_TEXTURE_BASE_LEVEL = 33084, GL_TEXTURE_MAX_LEVEL = 33085, GL_MAX_ELEMENTS_VERTICES = 33000;
    public static final int GL_MAX_ELEMENTS_INDICES = 33001, GL_ALIASED_POINT_SIZE_RANGE = 33901, GL_ALIASED_LINE_WIDTH_RANGE = 33902, GL_SMOOTH_POINT_SIZE_RANGE = 2834;
    public static final int GL_SMOOTH_POINT_SIZE_GRANULARITY = 2835, GL_SMOOTH_LINE_WIDTH_RANGE = 2850, GL_SMOOTH_LINE_WIDTH_GRANULARITY = 2851;
}
