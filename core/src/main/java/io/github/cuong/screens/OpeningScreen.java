package io.github.cuong.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.cuong.Main;

/**
 * Màn hình mở đầu (Opening Scene): giữ các hiệu ứng chạy nước rút
 * (rung nhẹ, vệt gió, bụi chân, lá/xoài rơi) và chuyển sang chọn màn khi người chơi click.
 */
public class OpeningScreen implements Screen {
    private static final int PARTICLE_COUNT = 8;
    private static final int SPEED_LINE_COUNT = 7;
    private static final int DUST_COUNT = 6;

    private final Main game;
    private final FitViewport viewport;
    private final Texture openingBgTex;
    private final Texture[] particleTextures;
    private final TextureRegion[] particleRegions;
    private final GlyphLayout layout = new GlyphLayout();

    private float elapsed = 0f;
    private boolean finished = false;

    // Trạng thái lá & xoài rơi thật
    private final float[] partX = new float[PARTICLE_COUNT];
    private final float[] partY = new float[PARTICLE_COUNT];
    private final float[] partSpeedY = new float[PARTICLE_COUNT];
    private final float[] partRot = new float[PARTICLE_COUNT];
    private final float[] partRotSpeed = new float[PARTICLE_COUNT];
    private final float[] partSize = new float[PARTICLE_COUNT];
    private final int[] partTexIdx = new int[PARTICLE_COUNT];

    // Vệt gió tốc độ chạy nước rút
    private final float[] lineX = new float[SPEED_LINE_COUNT];
    private final float[] lineY = new float[SPEED_LINE_COUNT];
    private final float[] lineLen = new float[SPEED_LINE_COUNT];
    private final float[] lineSpeed = new float[SPEED_LINE_COUNT];

    // Bụi chân sau gót nhân vật
    private final float[] dustX = new float[DUST_COUNT];
    private final float[] dustY = new float[DUST_COUNT];
    private final float[] dustLife = new float[DUST_COUNT];

    public OpeningScreen(Main game) {
        this.game = game;
        this.viewport = new FitViewport(Main.V_WIDTH, Main.V_HEIGHT);

        this.openingBgTex = new Texture(Gdx.files.internal("screens/opening_bg.jpg"));
        this.openingBgTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        this.particleTextures = new Texture[6];
        this.particleRegions = new TextureRegion[6];
        for (int i = 0; i < 3; i++) {
            particleTextures[i] = loadNearest("screens/particles/leaf_" + i + ".png");
            particleRegions[i] = new TextureRegion(particleTextures[i]);
            particleTextures[i + 3] = loadNearest("screens/particles/mango_" + i + ".png");
            particleRegions[i + 3] = new TextureRegion(particleTextures[i + 3]);
        }

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            partTexIdx[i] = i % particleRegions.length;
            partX[i] = MathUtils.random(30f, Main.V_WIDTH - 40f);
            partY[i] = MathUtils.random(140f, Main.V_HEIGHT + 40f);
            partSpeedY[i] = MathUtils.random(28f, 52f);
            partRot[i] = MathUtils.random(0f, 360f);
            partRotSpeed[i] = MathUtils.random(-70f, 70f);
            partSize[i] = (partTexIdx[i] >= 3) ? MathUtils.random(20f, 26f) : MathUtils.random(18f, 24f);
        }

        for (int i = 0; i < SPEED_LINE_COUNT; i++) {
            lineX[i] = MathUtils.random(0f, Main.V_WIDTH);
            lineY[i] = MathUtils.random(60f, 320f);
            lineLen[i] = MathUtils.random(36f, 74f);
            lineSpeed[i] = MathUtils.random(420f, 650f);
        }

        for (int i = 0; i < DUST_COUNT; i++) {
            resetDust(i, i * 0.12f);
        }
    }

    private Texture loadNearest(String path) {
        Texture tex = new Texture(Gdx.files.internal(path));
        tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return tex;
    }

    private void resetDust(int i, float initialLife) {
        dustX[i] = MathUtils.random(370f, 415f);
        dustY[i] = MathUtils.random(32f, 56f);
        dustLife[i] = initialLife;
    }

    @Override
    public void show() {
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    @Override
    public void render(float delta) {
        if (finished) {
            return;
        }

        elapsed += delta;

        // Click chuột hoặc nhấn SPACE / ENTER để chuyển sang màn chọn cấp độ
        if ((elapsed > 0.15f && Gdx.input.justTouched())
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            goToLevelSelect();
            return;
        }

        updateEffects(delta);

        ScreenUtils.clear(0.05f, 0.04f, 0.04f, 1f);
        viewport.apply();

        // Rung nhẹ theo nhịp bước chạy (1.2px)
        float runShakeY = MathUtils.round(MathUtils.sin(elapsed * 22f) * 1.2f);

        game.batch.setProjectionMatrix(viewport.getCamera().combined);
        game.batch.begin();
        game.batch.setColor(Color.WHITE);
        game.batch.draw(openingBgTex, 0f, runShakeY, Main.V_WIDTH, Main.V_HEIGHT);
        drawFallingParticles();
        game.batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        game.shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        drawSpeedLinesAndDust();
        game.shapeRenderer.end();

        // Nhắc người chơi click để vào màn chọn cấp độ
        float blinkAlpha = 0.55f + 0.45f * MathUtils.sin(elapsed * 5f);
        String hintText = "[Click / SPACE] Tiếp tục";
        layout.setText(game.font, hintText);
        game.batch.begin();
        game.font.setColor(1f, 0.96f, 0.85f, blinkAlpha);
        game.font.draw(game.batch, hintText, Main.V_WIDTH - layout.width - 14f, 24f);
        game.batch.end();
    }

    private void updateEffects(float delta) {
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            partY[i] -= partSpeedY[i] * delta;
            partX[i] += MathUtils.sin(elapsed * 2.2f + i) * 18f * delta;
            partRot[i] += partRotSpeed[i] * delta;
            if (partY[i] < -30f) {
                partY[i] = Main.V_HEIGHT + MathUtils.random(10f, 35f);
                partX[i] = MathUtils.random(30f, Main.V_WIDTH - 40f);
            }
        }

        for (int i = 0; i < SPEED_LINE_COUNT; i++) {
            lineX[i] -= lineSpeed[i] * delta;
            if (lineX[i] + lineLen[i] < 0f) {
                lineX[i] = Main.V_WIDTH + MathUtils.random(10f, 120f);
                lineY[i] = MathUtils.random(60f, 310f);
            }
        }

        for (int i = 0; i < DUST_COUNT; i++) {
            dustLife[i] += delta;
            dustX[i] -= 110f * delta;
            dustY[i] += 22f * delta;
            if (dustLife[i] >= 0.7f) {
                resetDust(i, 0f);
            }
        }
    }

    private void drawFallingParticles() {
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            TextureRegion region = particleRegions[partTexIdx[i]];
            float aspect = (float) region.getRegionWidth() / region.getRegionHeight();
            float h = partSize[i];
            float w = h * aspect;
            game.batch.draw(region, partX[i], partY[i], w / 2f, h / 2f, w, h, 1f, 1f, partRot[i]);
        }
    }

    private void drawSpeedLinesAndDust() {
        ShapeRenderer sr = game.shapeRenderer;

        // Vệt gió tốc độ chạy nước rút
        for (int i = 0; i < SPEED_LINE_COUNT; i++) {
            sr.setColor(1f, 0.98f, 0.86f, 0.38f);
            sr.rect(lineX[i], lineY[i], lineLen[i], 3f);
        }

        // Bụi chân pixel sau gót giày nhân vật
        for (int i = 0; i < DUST_COUNT; i++) {
            float t = dustLife[i] / 0.7f;
            float alpha = Math.max(0f, 0.75f * (1f - t));
            float sz = 4f + 5f * t;
            sr.setColor(0.92f, 0.85f, 0.72f, alpha);
            sr.rect(dustX[i], dustY[i], sz, sz);
        }
    }

    private void goToLevelSelect() {
        if (finished) {
            return;
        }
        finished = true;
        game.setScreen(new LevelSelectScreen(game));
        dispose();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        openingBgTex.dispose();
        for (Texture tex : particleTextures) {
            if (tex != null) {
                tex.dispose();
            }
        }
    }
}
