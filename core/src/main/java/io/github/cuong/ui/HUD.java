package io.github.cuong.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.cuong.entities.Player;
import io.github.cuong.managers.TimeManager;

public class HUD {
    private static final String GOLD_ICON_PATH = "ui/gold_coin.png";
    private static final String HEART_ICON_PATH = "ui/heart.png";
    private static final float GOLD_BOX_X = 16f;
    private static final float GOLD_BOX_W = 152f;
    private static final float GOLD_BOX_H = 32f;
    private static final float GOLD_ICON_SIZE = 24f;
    private static final float HEART_SIZE = 24f;
    private static final float HEART_SPACING = 6f;
    private static final Color GOLD_BOX_BG = new Color(0.55f, 0.38f, 0.22f, 1f);

    private final float virtualWidth;
    private final float virtualHeight;
    private final GlyphLayout layout = new GlyphLayout();
    private Texture goldCoinTexture;
    private Texture heartTexture;

    public HUD(float virtualWidth, float virtualHeight) {
        this.virtualWidth = virtualWidth;
        this.virtualHeight = virtualHeight;
        loadAssets();
    }

    private void loadAssets() {
        FileHandle file = Gdx.files.internal(GOLD_ICON_PATH);
        if (file.exists()) {
            goldCoinTexture = new Texture(file);
            goldCoinTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
        FileHandle heartFile = Gdx.files.internal(HEART_ICON_PATH);
        if (heartFile.exists()) {
            heartTexture = new Texture(heartFile);
            heartTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
    }

    public void renderShapes(ShapeRenderer shapeRenderer, Player player) {
        float boxY = virtualHeight - 44f;
        float border = 3f;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        // Vien den pixel 3px dong bo voi nut Xem Diem & Xem TKB
        shapeRenderer.setColor(Color.BLACK);
        shapeRenderer.rect(GOLD_BOX_X - border, boxY - border,
                GOLD_BOX_W + border * 2f, GOLD_BOX_H + border * 2f);

        // Nen nau vang chua bo dem vang
        shapeRenderer.setColor(GOLD_BOX_BG);
        shapeRenderer.rect(GOLD_BOX_X, boxY, GOLD_BOX_W, GOLD_BOX_H);

        if (goldCoinTexture == null) {
            float centerX = GOLD_BOX_X + 8f + GOLD_ICON_SIZE / 2f;
            float centerY = boxY + GOLD_BOX_H / 2f;
            shapeRenderer.setColor(0.82f, 0.58f, 0.08f, 1f);
            shapeRenderer.circle(centerX, centerY, GOLD_ICON_SIZE / 2f, 24);
            shapeRenderer.setColor(Color.GOLD);
            shapeRenderer.circle(centerX, centerY, GOLD_ICON_SIZE / 2f - 2.5f, 24);
        }
        shapeRenderer.end();
    }

    public void renderText(SpriteBatch batch, BitmapFont font, Player player, TimeManager timeManager) {
        batch.begin();

        float boxY = virtualHeight - 44f;
        float iconX = GOLD_BOX_X + 8f;
        float iconY = boxY + (GOLD_BOX_H - GOLD_ICON_SIZE) / 2f;

        if (goldCoinTexture != null) {
            batch.setColor(Color.WHITE);
            batch.draw(goldCoinTexture, iconX, iconY, GOLD_ICON_SIZE, GOLD_ICON_SIZE);
        }

        // Vẽ số tim còn lại ngay bên dưới thanh vàng ở góc trên bên trái
        if (heartTexture != null) {
            float heartY = boxY - HEART_SIZE - 10f;
            batch.setColor(Color.WHITE);
            for (int i = 0; i < player.getHearts(); i++) {
                float heartX = GOLD_BOX_X + i * (HEART_SIZE + HEART_SPACING);
                batch.draw(heartTexture, heartX, heartY, HEART_SIZE, HEART_SIZE);
            }
        }

        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;

        font.getData().setScale(1.35f);
        font.setColor(Color.GOLD);
        String goldText = player.gold + " G";
        layout.setText(font, goldText);
        float goldTextX = iconX + GOLD_ICON_SIZE + 10f;
        float goldTextY = boxY + (GOLD_BOX_H + layout.height) / 2f;
        font.draw(batch, layout, goldTextX, goldTextY);

        // Hiển thị ngày và giờ bên góc phải
        font.getData().setScale(1.05f);
        font.setColor(Color.CYAN);
        font.draw(batch, "NGÀY: " + timeManager.currentDay + " / 3", virtualWidth - 130f, virtualHeight - 18f);
        font.draw(batch, "GIỜ: " + timeManager.getFormattedTime(), virtualWidth - 130f, virtualHeight - 44f);

        font.getData().setScale(oldScaleX, oldScaleY);

        batch.end();
    }

    public void dispose() {
        if (goldCoinTexture != null) {
            goldCoinTexture.dispose();
            goldCoinTexture = null;
        }
        if (heartTexture != null) {
            heartTexture.dispose();
            heartTexture = null;
        }
    }
}
