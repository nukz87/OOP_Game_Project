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
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.cuong.Main;
import io.github.cuong.levels.LevelConfig;
import io.github.cuong.managers.AudioManager;
import io.github.cuong.ui.UiButton;

/**
 * Màn hình chọn cấp độ chơi: sử dụng nền pixel-art với các thẻ màn chơi,
 * nút bật/tắt âm thanh ở góc trên bên phải và hiệu ứng lá/xoài thật rơi nhẹ.
 */
public class LevelSelectScreen implements Screen {
    private static final float UNLOCK_DELAY = 0.7f;
    private static final int FALL_COUNT = 14;
    private static final int LEAF_VARIANTS = 6;
    private static final int MANGO_VARIANTS = 6;

    private final Main game;
    private final FitViewport viewport;
    private final LevelConfig[] levels;
    private final Rectangle[] levelHitboxes;

    private final Texture bgTex;
    private final Texture volumeOnTex;
    private final Texture volumeOffTex;
    private final Texture[] dropTextures;
    private final TextureRegion[] dropRegions;

    private final Rectangle volumeButtonRect = new Rectangle(734f, 416f, 50f, 46f);
    private final UiButton introButton = new UiButton(
            668f, 16f, 116f, 32f, "XEM INTRO",
            new Color(0.24f, 0.15f, 0.08f, 0.92f),
            new Color(0.78f, 0.06f, 0.18f, 1f),
            new Color(0.96f, 0.77f, 0.24f, 1f));

    private final Vector2 touchPos = new Vector2();
    private final GlyphLayout layout = new GlyphLayout();

    private float screenTime = 0f;
    private String noticeText = null;
    private Color noticeColor = Color.GOLD;
    private float noticeTimer = 0f;
    private boolean disposed = false;

    private final float[] dropX = new float[FALL_COUNT];
    private final float[] dropY = new float[FALL_COUNT];
    private final float[] dropSpeed = new float[FALL_COUNT];
    private final float[] dropRot = new float[FALL_COUNT];
    private final float[] dropRotSpeed = new float[FALL_COUNT];
    private final float[] dropSize = new float[FALL_COUNT];
    private final int[] dropSpriteIdx = new int[FALL_COUNT];

    public LevelSelectScreen(Main game) {
        this.game = game;
        this.viewport = new FitViewport(Main.V_WIDTH, Main.V_HEIGHT);
        this.levels = LevelConfig.createDefaultLevels();

        this.bgTex = new Texture(Gdx.files.internal("screens/level_select_bg.jpg"));
        this.bgTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        this.volumeOnTex = new Texture(Gdx.files.internal("screens/volume_on.png"));
        this.volumeOnTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        this.volumeOffTex = new Texture(Gdx.files.internal("screens/volume_off.png"));
        this.volumeOffTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        this.dropTextures = new Texture[LEAF_VARIANTS + MANGO_VARIANTS];
        this.dropRegions = new TextureRegion[LEAF_VARIANTS + MANGO_VARIANTS];
        for (int i = 0; i < LEAF_VARIANTS; i++) {
            dropTextures[i] = loadNearest("screens/particles/leaf_" + i + ".png");
            dropRegions[i] = new TextureRegion(dropTextures[i]);
        }
        for (int i = 0; i < MANGO_VARIANTS; i++) {
            dropTextures[LEAF_VARIANTS + i] = loadNearest("screens/particles/mango_" + i + ".png");
            dropRegions[LEAF_VARIANTS + i] = new TextureRegion(dropTextures[LEAF_VARIANTS + i]);
        }

        // Khớp chính xác vùng click theo 7 thẻ gỗ trên ảnh nền level_select_bg.jpg (1024x576 -> 800x480)
        this.levelHitboxes = new Rectangle[] {
            new Rectangle(308f, 246f, 108f, 152f), // Màn 1 (mở khóa)
            new Rectangle(436f, 246f, 108f, 152f), // Màn 2
            new Rectangle(567f, 246f, 108f, 152f), // Màn 3 (có pin máy bay)
            new Rectangle(227f, 76f, 108f, 153f),  // Màn 4
            new Rectangle(366f, 76f, 108f, 153f),  // Màn 5
            new Rectangle(506f, 76f, 108f, 153f),  // Màn 6
            new Rectangle(645f, 76f, 108f, 153f)   // Màn 7 (có pin bạn nữ)
        };

        for (int i = 0; i < FALL_COUNT; i++) {
            boolean isMango = (i % 3 == 0);
            dropSpriteIdx[i] = isMango
                    ? LEAF_VARIANTS + (i % MANGO_VARIANTS)
                    : (i % LEAF_VARIANTS);
            dropX[i] = MathUtils.random(30f, Main.V_WIDTH - 40f);
            dropY[i] = MathUtils.random(80f, Main.V_HEIGHT);
            dropSpeed[i] = isMango ? MathUtils.random(32f, 52f) : MathUtils.random(20f, 38f);
            dropRot[i] = MathUtils.random(0f, 360f);
            dropRotSpeed[i] = MathUtils.random(-55f, 55f);
            dropSize[i] = isMango ? MathUtils.random(20f, 26f) : MathUtils.random(17f, 23f);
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
        if (disposed) {
            return;
        }

        screenTime += delta;
        if (noticeTimer > 0f) {
            noticeTimer -= delta;
        }
        updateDrops(delta);

        touchPos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(touchPos);

        handleInput();
        if (disposed) {
            return;
        }

        ScreenUtils.clear(0.15f, 0.10f, 0.12f, 1f);
        viewport.apply();

        // 1. Vẽ nền chính + lá xoài và quả xoài rơi thật bằng SpriteBatch
        game.batch.setProjectionMatrix(viewport.getCamera().combined);
        game.batch.begin();
        game.batch.setColor(Color.WHITE);
        game.batch.draw(bgTex, 0f, 0f, Main.V_WIDTH, Main.V_HEIGHT);
        drawFallingSprites();
        game.batch.end();

        // 2. Vẽ hiệu ứng mở khóa ban đầu, nút Intro và hộp thông báo
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        game.shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        if (screenTime < UNLOCK_DELAY) {
            Rectangle r1 = levelHitboxes[0];
            game.shapeRenderer.setColor(0.12f, 0.10f, 0.12f, 0.72f * (1f - screenTime / UNLOCK_DELAY));
            game.shapeRenderer.rect(r1.x, r1.y, r1.width, r1.height);
        }

        introButton.drawShape(game.shapeRenderer, touchPos.x, touchPos.y, true);

        if (noticeTimer > 0f && noticeText != null) {
            game.shapeRenderer.setColor(0.12f, 0.08f, 0.06f, 0.88f);
            game.shapeRenderer.rect(200f, 16f, 430f, 32f);
        }
        game.shapeRenderer.end();

        // Viền sáng vàng quanh Màn 1 khi đã mở khóa và đang hover
        boolean level1Ready = screenTime >= UNLOCK_DELAY;
        boolean hoverLevel1 = level1Ready && levelHitboxes[0].contains(touchPos.x, touchPos.y);
        if (level1Ready) {
            game.shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            float pulse = 0.65f + 0.35f * MathUtils.sin(screenTime * 4f);
            game.shapeRenderer.setColor(hoverLevel1 ? Color.GOLD : new Color(0.96f, 0.77f, 0.24f, pulse * 0.75f));
            Rectangle r1 = levelHitboxes[0];
            game.shapeRenderer.rect(r1.x - 2f, r1.y - 2f, r1.width + 4f, r1.height + 4f);
            if (hoverLevel1) {
                game.shapeRenderer.rect(r1.x - 4f, r1.y - 4f, r1.width + 8f, r1.height + 8f);
            }
            game.shapeRenderer.end();
        }

        // 3. Vẽ icon Volume (bật/tắt) góc trên phải và chữ nút Intro / thông báo
        boolean muted = AudioManager.getInstance().isMuted();
        boolean volHover = volumeButtonRect.contains(touchPos.x, touchPos.y);
        float volScale = volHover ? 1.08f : 1.0f;
        float vw = volumeButtonRect.width * volScale;
        float vh = volumeButtonRect.height * volScale;
        float vx = volumeButtonRect.x + (volumeButtonRect.width - vw) / 2f;
        float vy = volumeButtonRect.y + (volumeButtonRect.height - vh) / 2f;

        game.batch.begin();
        game.batch.setColor(Color.WHITE);
        game.batch.draw(muted ? volumeOffTex : volumeOnTex, vx, vy, vw, vh);

        introButton.drawText(game.batch, game.font, true);

        if (hoverLevel1) {
            String playLabel = "MÀN 1: BẮT ĐẦU";
            layout.setText(game.font, playLabel);
            game.font.setColor(Color.GOLD);
            game.font.draw(game.batch, playLabel,
                    levelHitboxes[0].x + (levelHitboxes[0].width - layout.width) / 2f,
                    levelHitboxes[0].y - 8f);
        }

        if (noticeTimer > 0f && noticeText != null) {
            layout.setText(game.font, noticeText);
            game.font.setColor(noticeColor);
            game.font.draw(game.batch, noticeText, 200f + (430f - layout.width) / 2f, 37f);
        }
        game.batch.end();
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            toggleAudio();
        }

        if (!Gdx.input.justTouched()) {
            return;
        }

        if (volumeButtonRect.contains(touchPos.x, touchPos.y)) {
            toggleAudio();
            return;
        }

        if (introButton.contains(touchPos.x, touchPos.y)) {
            game.setScreen(new OpeningScreen(game));
            dispose();
            return;
        }

        if (screenTime < UNLOCK_DELAY) {
            return;
        }

        for (int i = 0; i < levelHitboxes.length && i < levels.length; i++) {
            if (levelHitboxes[i].contains(touchPos.x, touchPos.y)) {
                LevelConfig cfg = levels[i];
                if (cfg.isUnlocked()) {
                    AudioManager.getInstance().playSfx("click");
                    game.setScreen(new GuideScreen(game, cfg));
                    dispose();
                } else {
                    showNotice("Màn " + cfg.getLevelNumber() + " đang khóa! Hãy vượt qua Màn 1 trước.", Color.GOLD);
                }
                return;
            }
        }
    }

    private void toggleAudio() {
        boolean nowMuted = AudioManager.getInstance().toggleMute();
        showNotice(nowMuted ? "Âm thanh hiệu ứng: ĐÃ TẮT" : "Âm thanh hiệu ứng: ĐANG BẬT",
                nowMuted ? Color.SALMON : Color.GREEN);
    }

    private void showNotice(String text, Color color) {
        this.noticeText = text;
        this.noticeColor = color;
        this.noticeTimer = 2.0f;
    }

    private void updateDrops(float delta) {
        for (int i = 0; i < FALL_COUNT; i++) {
            dropY[i] -= dropSpeed[i] * delta;
            dropX[i] += MathUtils.sin(screenTime * 1.7f + i) * 14f * delta;
            dropRot[i] += dropRotSpeed[i] * delta;
            if (dropY[i] < 40f) {
                dropY[i] = Main.V_HEIGHT + MathUtils.random(10f, 40f);
                dropX[i] = MathUtils.random(30f, Main.V_WIDTH - 40f);
            }
        }
    }

    private void drawFallingSprites() {
        for (int i = 0; i < FALL_COUNT; i++) {
            TextureRegion region = dropRegions[dropSpriteIdx[i]];
            float aspect = (float) region.getRegionWidth() / region.getRegionHeight();
            float h = dropSize[i];
            float w = h * aspect;
            game.batch.draw(region, dropX[i], dropY[i], w / 2f, h / 2f, w, h, 1f, 1f, dropRot[i]);
        }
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
        bgTex.dispose();
        volumeOnTex.dispose();
        volumeOffTex.dispose();
        for (Texture tex : dropTextures) {
            if (tex != null) {
                tex.dispose();
            }
        }
    }
}
