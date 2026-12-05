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
import io.github.cuong.levels.LevelConfig;

/**
 * Màn hình chiến thắng (LEVEL CLEAR): hiển thị ảnh nền pixel-art,
 * hiệu ứng tán lá và quả xoài rung nhẹ ở 4 góc cùng nút/chữ Press ở góc phải dưới để quay về chọn màn.
 */
public class WinScreen implements Screen {
    private static final int LEAF_VARIANTS = 4;
    private static final int MANGO_VARIANTS = 4;

    private final Main game;
    private final FitViewport viewport;
    private final Texture winBgTex;
    private final Texture[] leafTextures = new Texture[LEAF_VARIANTS];
    private final TextureRegion[] leafRegions = new TextureRegion[LEAF_VARIANTS];
    private final Texture[] mangoTextures = new Texture[MANGO_VARIANTS];
    private final TextureRegion[] mangoRegions = new TextureRegion[MANGO_VARIANTS];
    private final GlyphLayout layout = new GlyphLayout();

    private float elapsed = 0f;
    private boolean finished = false;
    private boolean disposed = false;

    // Tọa độ các tán lá rung nhẹ ở 4 góc màn hình (x, y, size, baseRot, phase)
    private static final float[][] CORNER_LEAVES = {
        // Góc trên trái
        { 14f, 418f, 34f, -15f, 0.0f },
        { 72f, 434f, 30f, 18f, 1.1f },
        { 32f, 355f, 28f, -25f, 2.2f },
        // Góc trên phải
        { 746f, 422f, 34f, 20f, 0.7f },
        { 692f, 436f, 30f, -14f, 1.8f },
        { 736f, 358f, 28f, 24f, 2.9f },
        // Góc dưới trái
        { 18f, 30f, 32f, 12f, 0.4f },
        { 82f, 16f, 28f, -18f, 1.5f },
        // Góc dưới phải
        { 748f, 52f, 30f, -16f, 0.9f },
        { 680f, 20f, 26f, 15f, 2.4f }
    };

    // Tọa độ các quả xoài rung rung ở 4 góc màn hình (x, y, size, phase)
    private static final float[][] CORNER_MANGOS = {
        { 26f, 392f, 30f, 0.2f },
        { 105f, 346f, 28f, 1.4f },
        { 722f, 388f, 30f, 0.8f },
        { 645f, 340f, 26f, 2.1f },
        { 34f, 58f, 28f, 1.0f },
        { 708f, 64f, 28f, 2.6f }
    };

    public WinScreen(Main game) {
        this(game, LevelConfig.getLevel1(), 3, 3);
    }

    public WinScreen(Main game, LevelConfig levelConfig, int gradeACount, int remainingHearts) {
        this.game = game;
        this.viewport = new FitViewport(Main.V_WIDTH, Main.V_HEIGHT);

        this.winBgTex = loadNearest("screens/win_bg.jpg");
        for (int i = 0; i < LEAF_VARIANTS; i++) {
            leafTextures[i] = loadNearest("screens/particles/leaf_" + i + ".png");
            leafRegions[i] = new TextureRegion(leafTextures[i]);
        }
        for (int i = 0; i < MANGO_VARIANTS; i++) {
            mangoTextures[i] = loadNearest("screens/particles/mango_" + i + ".png");
            mangoRegions[i] = new TextureRegion(mangoTextures[i]);
        }
    }

    private Texture loadNearest(String path) {
        Texture tex = new Texture(Gdx.files.internal(path));
        tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return tex;
    }

    @Override
    public void show() {
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    @Override
    public void render(float delta) {
        if (finished || disposed) {
            return;
        }

        elapsed += delta;

        if (elapsed > 0.35f && (Gdx.input.justTouched()
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))) {
            returnToLevelSelect();
            return;
        }

        ScreenUtils.clear(0.08f, 0.06f, 0.12f, 1f);
        viewport.apply();

        game.batch.setProjectionMatrix(viewport.getCamera().combined);
        game.batch.begin();
        game.batch.setColor(Color.WHITE);
        game.batch.draw(winBgTex, 0f, 0f, Main.V_WIDTH, Main.V_HEIGHT);

        // Vẽ các tán lá đung đưa nhẹ ở 4 góc
        for (int i = 0; i < CORNER_LEAVES.length; i++) {
            float[] cfg = CORNER_LEAVES[i];
            TextureRegion region = leafRegions[i % LEAF_VARIANTS];
            float aspect = (float) region.getRegionWidth() / region.getRegionHeight();
            float h = cfg[2];
            float w = h * aspect;
            float swayX = MathUtils.sin(elapsed * 2.2f + cfg[4]) * 2.2f;
            float swayY = MathUtils.cos(elapsed * 1.8f + cfg[4]) * 1.2f;
            float rot = cfg[3] + MathUtils.sin(elapsed * 2.5f + cfg[4]) * 6.5f;
            game.batch.draw(region, cfg[0] + swayX, cfg[1] + swayY, w / 2f, h / 2f, w, h, 1f, 1f, rot);
        }

        // Vẽ các quả xoài rung nhẹ ở 4 góc
        for (int i = 0; i < CORNER_MANGOS.length; i++) {
            float[] cfg = CORNER_MANGOS[i];
            TextureRegion region = mangoRegions[i % MANGO_VARIANTS];
            float aspect = (float) region.getRegionWidth() / region.getRegionHeight();
            float h = cfg[2];
            float w = h * aspect;
            float wobbleX = MathUtils.sin(elapsed * 3.6f + cfg[3]) * 1.4f;
            float wobbleY = MathUtils.cos(elapsed * 3.1f + cfg[3]) * 1.8f;
            float rot = MathUtils.sin(elapsed * 3.8f + cfg[3]) * 7.5f;
            game.batch.draw(region, cfg[0] + wobbleX, cfg[1] + wobbleY, w / 2f, h, w, h, 1f, 1f, rot);
        }
        game.batch.end();

        // Nền tối nhẹ cho dòng chữ PRESS ở góc phải dưới để dễ đọc trên tán lá
        String pressText = "PRESS [CLICK / SPACE]";
        layout.setText(game.font, pressText);
        float padX = 10f;
        float padY = 6f;
        float boxW = layout.width + padX * 2f;
        float boxH = layout.height + padY * 2f;
        float boxX = Main.V_WIDTH - boxW - 14f;
        float boxY = 12f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(0.08f, 0.05f, 0.06f, 0.72f);
        game.shapeRenderer.rect(boxX, boxY, boxW, boxH);
        game.shapeRenderer.end();

        // Chữ PRESS nhấp nháy ở góc phải dưới màn hình
        float blinkAlpha = 0.65f + 0.35f * MathUtils.sin(elapsed * 5f);
        game.batch.begin();
        game.font.setColor(1f, 0.92f, 0.45f, blinkAlpha);
        game.font.draw(game.batch, pressText, boxX + padX, boxY + boxH - padY);
        game.batch.end();
    }

    private void returnToLevelSelect() {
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
        if (disposed) {
            return;
        }
        disposed = true;
        winBgTex.dispose();
        for (Texture tex : leafTextures) {
            if (tex != null) {
                tex.dispose();
            }
        }
        for (Texture tex : mangoTextures) {
            if (tex != null) {
                tex.dispose();
            }
        }
    }
}
