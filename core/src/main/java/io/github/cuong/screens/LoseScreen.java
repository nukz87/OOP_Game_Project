package io.github.cuong.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.cuong.Main;

/**
 * Màn hình thua cuộc khi người chơi mất hết 3 tim: hiển thị khoảng 3 giây
 * với hiệu ứng rung, mưa giọt nước mắt pixel trước khi quay về LevelSelectScreen.
 */
public class LoseScreen implements Screen {
    private static final float DURATION = 3.2f;
    private static final int DROP_COUNT = 20;

    private final Main game;
    private final FitViewport viewport;
    private final Texture loseBgTex;
    private final GlyphLayout layout = new GlyphLayout();

    private float elapsed = 0f;
    private boolean finished = false;

    private final float[] dropX = new float[DROP_COUNT];
    private final float[] dropY = new float[DROP_COUNT];
    private final float[] dropSpeed = new float[DROP_COUNT];
    private final float[] dropLen = new float[DROP_COUNT];

    public LoseScreen(Main game) {
        this.game = game;
        this.viewport = new FitViewport(Main.V_WIDTH, Main.V_HEIGHT);
        this.loseBgTex = new Texture(Gdx.files.internal("screens/lose_bg.jpg"));
        this.loseBgTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        for (int i = 0; i < DROP_COUNT; i++) {
            dropX[i] = MathUtils.random(0f, Main.V_WIDTH);
            dropY[i] = MathUtils.random(0f, Main.V_HEIGHT);
            dropSpeed[i] = MathUtils.random(170f, 290f);
            dropLen[i] = MathUtils.random(10f, 20f);
        }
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

        if (elapsed >= DURATION
                || (elapsed > 0.6f && Gdx.input.justTouched())
                || (elapsed > 0.6f && (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                        || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)))) {
            returnToLevelSelect();
            return;
        }

        updateDrops(delta);

        ScreenUtils.clear(0.18f, 0.12f, 0.21f, 1f);
        viewport.apply();

        // Hiệu ứng rung mạnh khi vừa thua (0..0.55s) + rung nấc nhẹ liên tục
        float impactShake = (elapsed < 0.55f) ? (1f - elapsed / 0.55f) * 5.5f : 0f;
        float sobBounceY = MathUtils.sin(elapsed * 26f) * 1.4f;
        float offsetX = MathUtils.sin(elapsed * 55f) * impactShake;
        float offsetY = MathUtils.cos(elapsed * 48f) * impactShake + sobBounceY;

        game.batch.setProjectionMatrix(viewport.getCamera().combined);
        game.batch.begin();
        game.batch.setColor(Color.WHITE);
        game.batch.draw(loseBgTex, offsetX, offsetY, Main.V_WIDTH, Main.V_HEIGHT);
        game.batch.end();

        // Vẽ mưa / giọt nước mắt pixel rơi và lớp phủ chuyển cảnh
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        game.shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (int i = 0; i < DROP_COUNT; i++) {
            game.shapeRenderer.setColor(0.45f, 0.80f, 1.0f, 0.52f);
            game.shapeRenderer.rect(dropX[i], dropY[i], 3f, dropLen[i]);
        }

        // Chớp đỏ nhẹ lúc mới hiện màn thua (0..0.4s)
        if (elapsed < 0.4f) {
            float flashAlpha = 0.45f * (1f - elapsed / 0.4f);
            game.shapeRenderer.setColor(0.85f, 0.10f, 0.15f, flashAlpha);
            game.shapeRenderer.rect(0f, 0f, Main.V_WIDTH, Main.V_HEIGHT);
        }

        // Fade tối dần ở 0.5s cuối trước khi quay lại Chọn Màn
        if (elapsed > DURATION - 0.5f) {
            float fadeAlpha = Math.min(1f, (elapsed - (DURATION - 0.5f)) / 0.5f);
            game.shapeRenderer.setColor(0.08f, 0.05f, 0.09f, fadeAlpha);
            game.shapeRenderer.rect(0f, 0f, Main.V_WIDTH, Main.V_HEIGHT);
        }
        game.shapeRenderer.end();

        // Thông báo nhỏ phía dưới
        String msg = "Bạn đã bỏ lỡ quá 3 buổi điểm danh! Quay lại chọn màn...";
        layout.setText(game.font, msg);
        game.batch.begin();
        game.font.setColor(1f, 0.90f, 0.55f, 0.92f);
        game.font.draw(game.batch, msg, (Main.V_WIDTH - layout.width) / 2f, 36f);
        game.batch.end();
    }

    private void updateDrops(float delta) {
        for (int i = 0; i < DROP_COUNT; i++) {
            dropY[i] -= dropSpeed[i] * delta;
            if (dropY[i] + dropLen[i] < 0f) {
                dropY[i] = Main.V_HEIGHT + MathUtils.random(10f, 40f);
                dropX[i] = MathUtils.random(0f, Main.V_WIDTH);
            }
        }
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
        loseBgTex.dispose();
    }
}
