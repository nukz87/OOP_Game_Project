package io.github.cuong.objects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import io.github.cuong.entities.Player;

/**
 * Light-yellow square zone on the map where the player can press E to end the current day.
 */
public class EndDayZone {
    public final Rectangle interactArea;
    public boolean isPlayerInRange = false;

    public EndDayZone(float x, float y, float width, float height) {
        this.interactArea = new Rectangle(x, y, width, height);
    }

    public void update(float delta, Player player) {
        isPlayerInRange = interactArea.overlaps(player.hitbox);
    }

    public void render(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(1f, 0.95f, 0.45f, 0.5f);
        shapeRenderer.rect(interactArea.x, interactArea.y, interactArea.width, interactArea.height);
    }

    public void renderPrompt(SpriteBatch batch, BitmapFont font, float virtualWidth) {
        if (isPlayerInRange) {
            font.setColor(Color.YELLOW);
            font.draw(batch, "[E] Kết thúc ngày", virtualWidth / 2f - 58f, 60f);
        }
    }
}
