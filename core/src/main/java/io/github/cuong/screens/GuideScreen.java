package io.github.cuong.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.cuong.Main;
import io.github.cuong.levels.LevelConfig;
import io.github.cuong.managers.AudioManager;

/**
 * Màn hình hiển thị Hướng dẫn chơi (Bước 1) và Điều kiện qua môn (Bước 2)
 * sử dụng trực tiếp 2 ảnh pixel-art thiết kế đồng bộ với màn chọn cấp độ.
 */
public class GuideScreen implements Screen {
    private final Main game;
    private final LevelConfig levelConfig;
    private final FitViewport viewport;
    private final Vector2 touchPos = new Vector2();

    private final Texture step1Tex;
    private final Texture step2Tex;

    // Vùng bấm khớp chính xác theo vị trí nút trên guide_step1.jpg và guide_step2.jpg (1024x571 -> 800x480)
    private final Rectangle step1BackRect = new Rectangle(39f, 18f, 186f, 46f);
    private final Rectangle step1NextRect = new Rectangle(549f, 18f, 212f, 46f);
    private final Rectangle step2BackRect = new Rectangle(39f, 16f, 186f, 46f);
    private final Rectangle step2StartRect = new Rectangle(497f, 16f, 265f, 46f);

    private int currentStep = 0; // 0: Hướng dẫn chơi, 1: Điều kiện qua môn
    private boolean disposed = false;

    public GuideScreen(Main game, LevelConfig levelConfig) {
        this.game = game;
        this.levelConfig = levelConfig;
        this.viewport = new FitViewport(Main.V_WIDTH, Main.V_HEIGHT);

        this.step1Tex = new Texture(Gdx.files.internal("screens/guide_step1.jpg"));
        this.step1Tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        this.step2Tex = new Texture(Gdx.files.internal("screens/guide_step2.jpg"));
        this.step2Tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
    }

    @Override
    public void show() {
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    @Override
    public void render(float delta) {
        if (disposed) {
            return;
        }

        touchPos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(touchPos);

        handleInput();
        if (disposed) {
            return;
        }

        ScreenUtils.clear(0.08f, 0.06f, 0.08f, 1f);
        viewport.apply();

        game.batch.setProjectionMatrix(viewport.getCamera().combined);
        game.batch.begin();
        game.batch.setColor(Color.WHITE);
        game.batch.draw(currentStep == 0 ? step1Tex : step2Tex, 0f, 0f, Main.V_WIDTH, Main.V_HEIGHT);
        game.batch.end();

        // Viền sáng vàng khi di chuột lên các nút điều hướng
        Rectangle leftRect = (currentStep == 0) ? step1BackRect : step2BackRect;
        Rectangle rightRect = (currentStep == 0) ? step1NextRect : step2StartRect;
        boolean hoverLeft = leftRect.contains(touchPos.x, touchPos.y);
        boolean hoverRight = rightRect.contains(touchPos.x, touchPos.y);

        if (hoverLeft || hoverRight) {
            game.shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
            game.shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            game.shapeRenderer.setColor(Color.GOLD);
            if (hoverLeft) {
                game.shapeRenderer.rect(leftRect.x, leftRect.y, leftRect.width, leftRect.height);
                game.shapeRenderer.rect(leftRect.x - 1f, leftRect.y - 1f, leftRect.width + 2f, leftRect.height + 2f);
            }
            if (hoverRight) {
                game.shapeRenderer.rect(rightRect.x, rightRect.y, rightRect.width, rightRect.height);
                game.shapeRenderer.rect(rightRect.x - 1f, rightRect.y - 1f, rightRect.width + 2f, rightRect.height + 2f);
            }
            game.shapeRenderer.end();
        }
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (currentStep == 1) {
                currentStep = 0;
            } else {
                goBackToLevelSelect();
            }
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (currentStep == 0) {
                currentStep = 1;
            } else {
                startLevel();
            }
            return;
        }

        if (!Gdx.input.justTouched()) {
            return;
        }

        Rectangle leftRect = (currentStep == 0) ? step1BackRect : step2BackRect;
        Rectangle rightRect = (currentStep == 0) ? step1NextRect : step2StartRect;

        if (leftRect.contains(touchPos.x, touchPos.y)) {
            AudioManager.getInstance().playSfx("click");
            if (currentStep == 0) {
                goBackToLevelSelect();
            } else {
                currentStep = 0;
            }
        } else if (rightRect.contains(touchPos.x, touchPos.y)) {
            AudioManager.getInstance().playSfx("click");
            if (currentStep == 0) {
                currentStep = 1;
            } else {
                startLevel();
            }
        }
    }

    private void goBackToLevelSelect() {
        game.setScreen(new LevelSelectScreen(game));
        dispose();
    }

    private void startLevel() {
        game.setScreen(new GameScreen(game, levelConfig));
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
        step1Tex.dispose();
        step2Tex.dispose();
    }
}
