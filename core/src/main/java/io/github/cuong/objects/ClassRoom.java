package io.github.cuong.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import io.github.cuong.entities.Player;

public class ClassRoom {
    public String nameRoom;
    public Vector2 position;
    public float width;
    public float height;
    
    public boolean isPlayerInRange;
    public boolean isAttended;

    public Rectangle interactArea;
    public Rectangle bounds;
    private String promptMessage = "[F] Vào lớp học";

    public ClassRoom(String nameRoom, float positionX, float positionY, float width, float height) {
        this.nameRoom = nameRoom;

        this.position = new Vector2(positionX, positionY);
        this.width = width;
        this.height = height;
        
        this.interactArea = new Rectangle((positionX + (width - 64f)/2f) - 40f, positionY - 30f,80f, 40f);

        bounds = new Rectangle(positionX, positionY, width, height);
    }

    public void update(float delta, Player player) {
        isPlayerInRange = false;
        if (interactArea.overlaps(player.hitbox)) {
            isPlayerInRange = true;
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(0f, 1f, 0f, 0.5f);
        shapeRenderer.rect(interactArea.x, interactArea.y, interactArea.width, interactArea.height);
    }

    public void renderPrompt(SpriteBatch batch, BitmapFont font, float V_WIDTH) {
        if (isPlayerInRange) {
            font.draw(batch, promptMessage, V_WIDTH/2f - 55f, 60f);
        }
    }

    public void dispose() {
    }
}
