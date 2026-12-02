package io.github.cuong.objects;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class BuildingSprite {
    private final TextureRegion region;
    private final float x;
    private final float y;
    private final float width;
    private final float height;

    public BuildingSprite(TextureRegion region, float x, float y, float width, float height) {
        this.region = region;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public float getPositionY() {
        return y;
    }

    public float getHeight() {
        return height;
    }

    public void render(SpriteBatch batch) {
        batch.draw(region, x, y, width, height);
    }
}
