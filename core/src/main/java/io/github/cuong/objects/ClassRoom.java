package io.github.cuong.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import io.github.cuong.entities.Player;

public class ClassRoom {
    public String nameRoom;
    public Vector2 position;
    public float width;
    public float height;
    
    public boolean isPlayerInRange;
    public boolean isAttended;

    private Texture texture;
    public Rectangle interactArea;
    public Rectangle bounds;

    public ClassRoom(String nameRoom, float positionX, float positionY, float width, float height) {
        this.nameRoom = nameRoom;

        this.position = new Vector2(positionX, positionY);
        this.width = width;
        this.height = height;
        
        this.interactArea = new Rectangle(positionX - 30f, positionY - 30f, width + 40f, height + 40f);

        this.texture = new Texture("images/buildingD3.png");
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        bounds = new Rectangle(positionX, positionY, width, height);
    }

    public void update(float delta, Player player) {
        isPlayerInRange = false;
        if (interactArea.overlaps(player.hitbox)) {
            isPlayerInRange = true;
        }
    }

    public void render(SpriteBatch batch) {
        batch.draw(texture, bounds.x, bounds.y, bounds.width, bounds.height);
    }

    public void dispose() {
        texture.dispose();
    }
}
