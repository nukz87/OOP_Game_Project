package io.github.cuong.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

/**
 * Thành phần nút bấm giao diện dùng chung cho các màn hình menu và hướng dẫn.
 */
public class UiButton {
    private final Rectangle bounds;
    private String text;
    private final Color normalColor;
    private final Color hoverColor;
    private final Color borderColor;
    private final GlyphLayout layout = new GlyphLayout();

    public UiButton(float x, float y, float width, float height, String text,
                    Color normalColor, Color hoverColor, Color borderColor) {
        this.bounds = new Rectangle(x, y, width, height);
        this.text = text;
        this.normalColor = normalColor;
        this.hoverColor = hoverColor;
        this.borderColor = borderColor;
    }

    public boolean contains(float x, float y) {
        return bounds.contains(x, y);
    }

    public void drawShape(ShapeRenderer sr, float mouseX, float mouseY, boolean enabled) {
        boolean hovered = enabled && contains(mouseX, mouseY);
        sr.setColor(hovered ? Color.GOLD : borderColor);
        sr.rect(bounds.x - 2f, bounds.y - 2f, bounds.width + 4f, bounds.height + 4f);

        if (!enabled) {
            sr.setColor(0.28f, 0.30f, 0.35f, 1f);
        } else {
            sr.setColor(hovered ? hoverColor : normalColor);
        }
        sr.rect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    public void drawText(SpriteBatch batch, BitmapFont font, boolean enabled) {
        layout.setText(font, text);
        float textX = bounds.x + (bounds.width - layout.width) / 2f;
        float textY = bounds.y + (bounds.height + layout.height) / 2f;
        font.setColor(enabled ? Color.WHITE : Color.LIGHT_GRAY);
        font.draw(batch, text, textX, textY);
    }

    public void setText(String text) {
        this.text = text;
    }

    public Rectangle getBounds() {
        return bounds;
    }
}
