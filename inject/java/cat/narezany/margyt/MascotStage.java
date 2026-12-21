package cat.narezany.margyt;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.view.MotionEvent;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * Small transparent GLES 2.0 stage for the onboarding mascot.
 *
 * It deliberately does no more than one static mesh needs: one shader, one
 * draw call, two textures, a soft studio light and procedural reactions on top
 * of drag rotation and a slow idle turn. Any missing asset or GL failure is
 * reported to the dialog, which swaps in a flat 2D fallback instead.
 */
final class MascotStage extends GLSurfaceView {
    interface Listener {
        void onFailed(Throwable error);
    }

    private final StageRenderer renderer;
    private final Listener listener;
    private volatile boolean failed;
    private float lastX;
    private float lastY;
    private long lastTime;
    private float lastVelocity;

    MascotStage(Context context, Listener listener) {
        super(context);
        this.listener = listener;
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8, 8, 8, 8, 16, 0);
        getHolder().setFormat(PixelFormat.TRANSLUCENT);
        setZOrderOnTop(true);
        setPreserveEGLContextOnPause(false);
        setBackgroundColor(Color.TRANSPARENT);
        int accent = Accent.colour();
        float[] accentRgb = {
                Color.red(accent) / 255f,
                Color.green(accent) / 255f,
                Color.blue(accent) / 255f
        };
        renderer = new StageRenderer(context.getApplicationContext(), accentRgb);
        setRenderer(renderer);
        setRenderMode(RENDERMODE_CONTINUOUSLY);
        setFocusable(true);
        setContentDescription(Local.of("Котокролик — потяни, чтобы повернуть"));
    }

    void setStep(int step) {
        renderer.setStep(step);
    }

    void beginDrag() {
        renderer.beginDrag();
    }

    void drag(float yawDelta, float pitchDelta, float yawVelocity) {
        renderer.drag(yawDelta, pitchDelta, yawVelocity);
    }

    void endDrag(float yawVelocity) {
        renderer.endDrag(yawVelocity);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                lastX = event.getX();
                lastY = event.getY();
                lastTime = System.nanoTime();
                lastVelocity = 0f;
                beginDrag();
                return true;
            case MotionEvent.ACTION_MOVE: {
                long now = System.nanoTime();
                float dx = event.getX() - lastX;
                float dy = event.getY() - lastY;
                float width = Math.max(1, getWidth());
                float yawDelta = dx * (2.4f / width);
                float pitchDelta = dy * (1.4f / width);
                long elapsed = Math.max(1L, now - lastTime);
                float velocity = Math.max(-6f, Math.min(6f, yawDelta / (elapsed / 1_000_000_000f)));
                lastVelocity = lastVelocity * 0.35f + velocity * 0.65f;
                drag(yawDelta, pitchDelta, lastVelocity);
                lastX = event.getX();
                lastY = event.getY();
                lastTime = now;
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                endDrag(event.getActionMasked() == MotionEvent.ACTION_UP ? lastVelocity : 0f);
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private void reportFailed(Throwable error) {
        post(() -> {
            if (failed) return;
            failed = true;
            if (listener != null) listener.onFailed(error);
        });
    }

    private final class StageRenderer implements GLSurfaceView.Renderer {
        private static final String VERTEX_SHADER =
                "uniform mat4 uMvp;\n" +
                "uniform mat4 uModel;\n" +
                "attribute vec3 aPosition;\n" +
                "attribute vec3 aNormal;\n" +
                "attribute vec2 aTexCoord;\n" +
                "varying vec3 vNormal;\n" +
                "varying vec2 vUv;\n" +
                "void main() {\n" +
                "    vec4 world = uModel * vec4(aPosition, 1.0);\n" +
                "    vNormal = (uModel * vec4(aNormal, 0.0)).xyz;\n" +
                "    vUv = aTexCoord;\n" +
                "    gl_Position = uMvp * world;\n" +
                "}\n";
        private static final String FRAGMENT_SHADER =
                "precision mediump float;\n" +
                "uniform sampler2D uBase;\n" +
                "uniform sampler2D uMr;\n" +
                "uniform vec3 uAccent;\n" +
                "uniform float uFlash;\n" +
                "varying vec3 vNormal;\n" +
                "varying vec2 vUv;\n" +
                "void main() {\n" +
                "    vec4 base = texture2D(uBase, vUv);\n" +
                "    vec3 mr = texture2D(uMr, vUv).rgb;\n" +
                "    float roughness = clamp(mr.g, 0.16, 1.0);\n" +
                "    float metallic = clamp(mr.b, 0.0, 1.0);\n" +
                "    vec3 n = normalize(vNormal);\n" +
                "    vec3 key = normalize(vec3(0.35, 0.72, 0.85));\n" +
                "    vec3 fill = normalize(vec3(-0.7, 0.12, 0.4));\n" +
                "    float light = 0.42 + 0.62 * max(dot(n, key), 0.0)\n" +
                "            + 0.22 * max(dot(n, fill), 0.0);\n" +
                "    vec3 colour = base.rgb * light;\n" +
                "    vec3 halfDir = normalize(key + vec3(0.0, 0.0, 1.0));\n" +
                "    float spec = pow(max(dot(n, halfDir), 0.0), mix(96.0, 6.0, roughness));\n" +
                "    colour += vec3(mix(0.35, 0.95, metallic)) * spec * (1.0 - roughness * 0.65);\n" +
                "    float rim = pow(1.0 - clamp(n.z, 0.0, 1.0), 2.5);\n" +
                "    colour += base.rgb * rim * 0.06;\n" +
                "    colour = mix(colour, colour * 0.90 + uAccent * 0.10, uFlash);\n" +
                "    gl_FragColor = vec4(colour, 1.0);\n" +
                "}\n";

        private final Context context;
        private final float[] accent;
        private final float[] projection = new float[16];
        private final float[] view = new float[16];
        private final float[] modelMatrix = new float[16];
        private final float[] product = new float[16];
        private final float[] mvp = new float[16];

        private MascotModel model;
        private FloatBuffer vertices;
        private ShortBuffer indices;
        private int program;
        private int baseTexture;
        private int mrTexture;
        private int aPosition, aNormal, aTexCoord;
        private int uMvp, uModel, uBase, uMr, uAccent, uFlash;
        private boolean ready;
        private float yaw = 0.38f;
        private float pitch = 0.06f;
        private float velocityYaw;
        private long lastTouch;
        private long lastFrame;
        private long stepStart;
        private int step;

        StageRenderer(Context context, float[] accent) {
            this.context = context;
            this.accent = accent;
            stepStart = System.nanoTime();
            lastTouch = stepStart;
            Matrix.setLookAtM(view, 0, 0f, 0.02f, 4.4f, 0f, 0f, 0f, 0f, 1f, 0f);
        }

        synchronized void setStep(int value) {
            step = value;
            stepStart = System.nanoTime();
        }

        synchronized void beginDrag() {
            velocityYaw = 0f;
            lastTouch = System.nanoTime();
        }

        synchronized void drag(float yawDelta, float pitchDelta, float yawVelocity) {
            yaw += yawDelta;
            pitch = Math.max(-0.52f, Math.min(0.52f, pitch + pitchDelta));
            velocityYaw = Math.max(-6f, Math.min(6f, yawVelocity));
            lastTouch = System.nanoTime();
        }

        synchronized void endDrag(float yawVelocity) {
            velocityYaw = Math.max(-6f, Math.min(6f, yawVelocity));
            lastTouch = System.nanoTime();
        }

        @Override
        public void onSurfaceCreated(GL10 ignored, EGLConfig config) {
            // A new surface means a fresh EGL context: old GL names are gone.
            program = 0;
            baseTexture = 0;
            mrTexture = 0;
            vertices = null;
            indices = null;
            ready = false;
            if (model != null) {
                model.recycle();
                model = null;
            }
            try {
                model = MascotModel.load(context);
                createProgram();
                createBuffers();
                createTextures();
                GLES20.glDisable(GLES20.GL_BLEND);
                GLES20.glDisable(GLES20.GL_CULL_FACE);
                GLES20.glEnable(GLES20.GL_DEPTH_TEST);
                GLES20.glDepthFunc(GLES20.GL_LEQUAL);
                ready = true;
            } catch (Throwable error) {
                ready = false;
                cleanup();
                reportFailed(error);
            }
        }

        @Override
        public void onSurfaceChanged(GL10 ignored, int width, int height) {
            GLES20.glViewport(0, 0, Math.max(1, width), Math.max(1, height));
            Matrix.perspectiveM(projection, 0, 34f,
                    (float) Math.max(1, width) / (float) Math.max(1, height), 0.1f, 20f);
        }

        @Override
        public void onDrawFrame(GL10 ignored) {
            GLES20.glClearColor(0f, 0f, 0f, 0f);
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            if (!ready || model == null) return;

            float hop = 0f, tilt = 0f, scale = 1f, nod = 0f, flash = 0f;
            synchronized (this) {
                long now = System.nanoTime();
                float dt = lastFrame == 0L ? 0f : Math.min(0.05f, (now - lastFrame) / 1_000_000_000f);
                lastFrame = now;
                if (now - lastTouch > 1_100_000_000L) yaw += 0.35f * dt;
                if (Math.abs(velocityYaw) > 0.005f) {
                    yaw += velocityYaw * dt;
                    velocityYaw *= Math.max(0f, 1f - 3.2f * dt);
                }
                float reaction = (now - stepStart) / 1_400_000_000f;
                float t = reaction >= 0f && reaction < 1f ? reaction : 1f;
                float decay = (1f - t) * (1f - t);
                float wave = (float) Math.sin(Math.PI * 2f * t);
                hop = 0f; tilt = 0f; scale = 1f; nod = 0f;
                switch (step) {
                    case 0: // hello: a small hop and friendly head tilt
                        hop = Math.abs(wave) * 0.14f * decay;
                        tilt = (float) Math.sin(Math.PI * 4f * t) * 0.10f * decay;
                        break;
                    case 1: // sections and search: look left and right
                        tilt = (float) Math.sin(Math.PI * 3f * t) * 0.17f * decay;
                        break;
                    case 2: // appearance: a pleased little spin and pulse
                        yaw += (float) Math.sin(Math.PI * t) * 0.28f * decay;
                        scale = 1f + (float) Math.sin(Math.PI * t) * 0.055f;
                        break;
                    case 3: // privacy: a calm nod and crouch
                        nod = (float) Math.sin(Math.PI * 2f * t) * 0.09f * decay;
                        scale = 1f - (float) Math.sin(Math.PI * t) * 0.035f;
                        break;
                    case 4: // badges, channel and updates: a small celebration bounce
                        hop = Math.abs((float) Math.sin(Math.PI * 3f * t)) * 0.15f * decay;
                        tilt = (float) Math.sin(Math.PI * 6f * t) * 0.08f * decay;
                        break;
                    default:
                        break;
                }
                flash = reaction >= 0f && reaction < 1f
                        ? (float) Math.sin(Math.PI * t) * 0.75f : 0f;
            }

            Matrix.setIdentityM(modelMatrix, 0);
            Matrix.translateM(modelMatrix, 0, 0f, hop, 0f);
            Matrix.rotateM(modelMatrix, 0, (float) Math.toDegrees(yaw), 0f, 1f, 0f);
            Matrix.rotateM(modelMatrix, 0, (float) Math.toDegrees(pitch + nod), 1f, 0f, 0f);
            Matrix.rotateM(modelMatrix, 0, (float) Math.toDegrees(tilt), 0f, 0f, 1f);
            Matrix.scaleM(modelMatrix, 0, scale, scale, scale);
            Matrix.multiplyMM(product, 0, view, 0, modelMatrix, 0);
            Matrix.multiplyMM(mvp, 0, projection, 0, product, 0);

            GLES20.glUseProgram(program);
            GLES20.glUniformMatrix4fv(uMvp, 1, false, mvp, 0);
            GLES20.glUniformMatrix4fv(uModel, 1, false, modelMatrix, 0);
            GLES20.glUniform3f(uAccent, accent[0], accent[1], accent[2]);
            GLES20.glUniform1f(uFlash, flash);

            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, baseTexture);
            GLES20.glUniform1i(uBase, 0);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mrTexture);
            GLES20.glUniform1i(uMr, 1);

            GLES20.glEnableVertexAttribArray(aPosition);
            vertices.position(0);
            GLES20.glVertexAttribPointer(aPosition, 3, GLES20.GL_FLOAT, false, 32, vertices);
            GLES20.glEnableVertexAttribArray(aNormal);
            vertices.position(3);
            GLES20.glVertexAttribPointer(aNormal, 3, GLES20.GL_FLOAT, false, 32, vertices);
            GLES20.glEnableVertexAttribArray(aTexCoord);
            vertices.position(6);
            GLES20.glVertexAttribPointer(aTexCoord, 2, GLES20.GL_FLOAT, false, 32, vertices);
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, model.indexCount, GLES20.GL_UNSIGNED_SHORT, indices);
            GLES20.glDisableVertexAttribArray(aPosition);
            GLES20.glDisableVertexAttribArray(aNormal);
            GLES20.glDisableVertexAttribArray(aTexCoord);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        }

        private void createProgram() {
            int vertex = compile(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER);
            int fragment = compile(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER);
            int linked = GLES20.glCreateProgram();
            if (linked == 0) throw new IllegalStateException("mascot shader program could not be created");
            GLES20.glAttachShader(linked, vertex);
            GLES20.glAttachShader(linked, fragment);
            GLES20.glLinkProgram(linked);
            int[] status = new int[1];
            GLES20.glGetProgramiv(linked, GLES20.GL_LINK_STATUS, status, 0);
            GLES20.glDeleteShader(vertex);
            GLES20.glDeleteShader(fragment);
            if (status[0] == 0) {
                String log = GLES20.glGetProgramInfoLog(linked);
                GLES20.glDeleteProgram(linked);
                throw new IllegalStateException("mascot shader link failed: " + log);
            }
            program = linked;
            aPosition = GLES20.glGetAttribLocation(program, "aPosition");
            aNormal = GLES20.glGetAttribLocation(program, "aNormal");
            aTexCoord = GLES20.glGetAttribLocation(program, "aTexCoord");
            uMvp = GLES20.glGetUniformLocation(program, "uMvp");
            uModel = GLES20.glGetUniformLocation(program, "uModel");
            uBase = GLES20.glGetUniformLocation(program, "uBase");
            uMr = GLES20.glGetUniformLocation(program, "uMr");
            uAccent = GLES20.glGetUniformLocation(program, "uAccent");
            uFlash = GLES20.glGetUniformLocation(program, "uFlash");
            if (aPosition < 0 || aNormal < 0 || aTexCoord < 0 || uMvp < 0 || uModel < 0
                    || uBase < 0 || uMr < 0 || uAccent < 0 || uFlash < 0) {
                throw new IllegalStateException("mascot shader is missing an attribute or uniform");
            }
        }

        private int compile(int type, String source) {
            int shader = GLES20.glCreateShader(type);
            if (shader == 0) throw new IllegalStateException("mascot shader could not be created");
            GLES20.glShaderSource(shader, source);
            GLES20.glCompileShader(shader);
            int[] status = new int[1];
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0);
            if (status[0] == 0) {
                String log = GLES20.glGetShaderInfoLog(shader);
                GLES20.glDeleteShader(shader);
                throw new IllegalStateException("mascot shader compile failed: " + log);
            }
            return shader;
        }

        private void createBuffers() {
            vertices = ByteBuffer.allocateDirect(model.vertices.length * 4)
                    .order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer();
            vertices.put(model.vertices);
            vertices.position(0);
            indices = ByteBuffer.allocateDirect(model.indices.length * 2)
                    .order(ByteOrder.LITTLE_ENDIAN).asShortBuffer();
            indices.put(model.indices);
            indices.position(0);
        }

        private void createTextures() {
            try {
                baseTexture = uploadTexture(model.baseColour);
                mrTexture = uploadTexture(model.metallicRoughness);
            } finally {
                // Uploaded to the GPU; the decoded bitmaps are no longer needed.
                model.recycle();
            }
        }

        private int uploadTexture(Bitmap bitmap) {
            int[] names = new int[1];
            GLES20.glGenTextures(1, names, 0);
            if (names[0] == 0) throw new IllegalStateException("mascot texture could not be created");
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, names[0]);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0);
            GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
            return names[0];
        }

        private void cleanup() {
            if (program != 0) {
                GLES20.glDeleteProgram(program);
                program = 0;
            }
            if (baseTexture != 0 || mrTexture != 0) {
                GLES20.glDeleteTextures(2, new int[]{baseTexture, mrTexture}, 0);
                baseTexture = 0;
                mrTexture = 0;
            }
            if (model != null) {
                model.recycle();
                model = null;
            }
            vertices = null;
            indices = null;
            ready = false;
        }
    }
}
