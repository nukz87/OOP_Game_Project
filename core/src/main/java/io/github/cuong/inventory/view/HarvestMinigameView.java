package io.github.cuong.inventory.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import io.github.cuong.inventory.model.Blocks;

/**
 * Stardew Valley-style vertical bar harvest minigame:
 * - Player controls the green zone using SPACE (hold to rise, release to fall).
 * - Machine moves the red circle randomly with speed/direction scaled by mango
 * price.
 * - Keeping the red circle inside the green zone fills the secondary progress
 * bar;
 * leaving it outside slowly decays progress.
 * - When full, both bars hide and the pre-generated mango is placed into the
 * tray.
 */
public class HarvestMinigameView {
    public static final float CENTER_X = 140f;
    public static final float CENTER_Y = 240f;

    private static final float BAR_X = 95f;
    private static final float BAR_Y = 95f;
    private static final float BAR_WIDTH = 44f;
    private static final float BAR_HEIGHT = 280f;

    private static final float PROGRESS_BAR_X = BAR_X + BAR_WIDTH + 14f;
    private static final float PROGRESS_BAR_Y = BAR_Y;
    private static final float PROGRESS_BAR_WIDTH = 18f;
    private static final float PROGRESS_BAR_HEIGHT = BAR_HEIGHT;

    private static final float GREEN_ZONE_HEIGHT = 84f;
    private static final float CIRCLE_RADIUS = 10f;
    private static final float BAR_ACCEL = 1400f;
    private static final float BAR_GRAVITY = 1250f;
    private static final float MAX_BAR_SPEED = 340f;
    private static final float DEFAULT_HARVEST_FILL_SPEED = 0.35f; // Progress per second
    private static final float PROGRESS_DECAY_SPEED = 0.09f; // Decay per second when outside green zone

    private boolean active = false;
    private Blocks pendingBlock = null;

    private float greenZoneY = BAR_Y;
    private float greenZoneVelocity = 0f;

    private float circleY = BAR_Y + BAR_HEIGHT / 2f;
    private float circleVelocity = 0f;
    private float directionTimer = 0f;
    private float progress = 0f;
    private float harvestFillSpeed = DEFAULT_HARVEST_FILL_SPEED;

    private final Color frameColor = new Color(0.55f, 0.38f, 0.22f, 1f);
    private final Color barBgColor = new Color(0.24f, 0.36f, 0.56f, 1f);
    private final Color progressBgColor = new Color(0.22f, 0.16f, 0.12f, 1f);
    private final Color greenZoneColor = new Color(0.32f, 0.82f, 0.28f, 1f);
    private final Color progressFillColor = new Color(0.95f, 0.80f, 0.20f, 1f);

    public void startRound(Blocks nextMango) {
        this.pendingBlock = nextMango;
        this.active = (nextMango != null);
        this.progress = 0f;
        this.greenZoneY = BAR_Y;
        this.greenZoneVelocity = 0f;
        this.circleY = MathUtils.random(BAR_Y + CIRCLE_RADIUS, BAR_Y + BAR_HEIGHT - CIRCLE_RADIUS);
        randomizeCircleMotion();
    }

    public void clear() {
        this.active = false;
        this.pendingBlock = null;
        this.progress = 0f;
    }

    public boolean isActive() {
        return active;
    }

    public Blocks getPendingBlock() {
        return pendingBlock;
    }

    public float getHarvestFillSpeed() {
        return harvestFillSpeed;
    }

    public void setHarvestFillSpeed(float harvestFillSpeed) {
        this.harvestFillSpeed = Math.max(0.05f, harvestFillSpeed);
    }

    public void addHarvestSpeedBonus(float bonus) {
        this.harvestFillSpeed += bonus;
    }

    /**
     * Updates the minigame for one frame.
     * 
     * @return true on the frame the progress bar reaches 100% and completes the
     *         harvest.
     */
    public boolean update(float delta) {
        if (!active) {
            return false;
        }

        // 1. Player controls the green zone with SPACE (hold = rise, release = fall)
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE)) {
            greenZoneVelocity += BAR_ACCEL * delta;
        } else {
            greenZoneVelocity -= BAR_GRAVITY * delta;
        }
        greenZoneVelocity = MathUtils.clamp(greenZoneVelocity, -MAX_BAR_SPEED, MAX_BAR_SPEED);
        greenZoneY += greenZoneVelocity * delta;

        float maxGreenY = BAR_Y + BAR_HEIGHT - GREEN_ZONE_HEIGHT;
        if (greenZoneY <= BAR_Y) {
            greenZoneY = BAR_Y;
            greenZoneVelocity = 0f;
        } else if (greenZoneY >= maxGreenY) {
            greenZoneY = maxGreenY;
            greenZoneVelocity = 0f;
        }

        // 2. Machine moves the red circle randomly based on pending mango price
        directionTimer -= delta;
        if (directionTimer <= 0f) {
            randomizeCircleMotion();
        }
        circleY += circleVelocity * delta;
        float minCircleY = BAR_Y + CIRCLE_RADIUS;
        float maxCircleY = BAR_Y + BAR_HEIGHT - CIRCLE_RADIUS;
        if (circleY <= minCircleY) {
            circleY = minCircleY;
            circleVelocity = Math.abs(circleVelocity);
        } else if (circleY >= maxCircleY) {
            circleY = maxCircleY;
            circleVelocity = -Math.abs(circleVelocity);
        }

        // 3. Fill secondary progress bar while circle is inside the green zone,
        // otherwise decay
        boolean insideGreen = circleY >= greenZoneY && circleY <= greenZoneY + GREEN_ZONE_HEIGHT;
        if (insideGreen) {
            progress += harvestFillSpeed * delta;
            if (progress >= 1f) {
                progress = 1f;
                active = false;
                return true;
            }
        } else {
            progress = Math.max(0f, progress - PROGRESS_DECAY_SPEED * delta);
        }
        return false;
    }

    private void randomizeCircleMotion() {
        int price = pendingBlock != null ? pendingBlock.getPrice() : 20;
        float difficulty = MathUtils.clamp(price / 120f, 0.15f, 1.25f);

        float minSpeed = 55f + difficulty * 90f;
        float maxSpeed = 95f + difficulty * 165f;
        float speed = MathUtils.random(minSpeed, maxSpeed);
        float dir = MathUtils.randomBoolean() ? 1f : -1f;

        circleVelocity = speed * dir;
        float maxInterval = Math.max(0.45f, 1.25f - difficulty * 0.45f);
        directionTimer = MathUtils.random(0.50f, maxInterval);
    }

    public void drawShapes(ShapeRenderer shapeRenderer) {
        if (!active) {
            return;
        }

        // Outer frame for main bar
        shapeRenderer.setColor(frameColor);
        shapeRenderer.rect(BAR_X - 4f, BAR_Y - 4f, BAR_WIDTH + 8f, BAR_HEIGHT + 8f);

        // Main bar background
        shapeRenderer.setColor(barBgColor);
        shapeRenderer.rect(BAR_X, BAR_Y, BAR_WIDTH, BAR_HEIGHT);

        // Moving green zone
        shapeRenderer.setColor(greenZoneColor);
        shapeRenderer.rect(BAR_X + 2f, greenZoneY, BAR_WIDTH - 4f, GREEN_ZONE_HEIGHT);

        // Player-controlled red circle
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.circle(BAR_X + BAR_WIDTH / 2f, circleY, CIRCLE_RADIUS, 24);

        // Outer frame for secondary progress bar
        shapeRenderer.setColor(frameColor);
        shapeRenderer.rect(PROGRESS_BAR_X - 3f, PROGRESS_BAR_Y - 4f,
                PROGRESS_BAR_WIDTH + 6f, PROGRESS_BAR_HEIGHT + 8f);

        // Secondary progress bar background
        shapeRenderer.setColor(progressBgColor);
        shapeRenderer.rect(PROGRESS_BAR_X, PROGRESS_BAR_Y, PROGRESS_BAR_WIDTH, PROGRESS_BAR_HEIGHT);

        // Secondary progress bar fill
        if (progress > 0f) {
            shapeRenderer.setColor(progressFillColor);
            shapeRenderer.rect(PROGRESS_BAR_X + 2f, PROGRESS_BAR_Y,
                    PROGRESS_BAR_WIDTH - 4f, PROGRESS_BAR_HEIGHT * progress);
        }
    }

    public void drawText(SpriteBatch batch, BitmapFont font) {
        font.setColor(Color.WHITE);
        font.draw(batch, "HÁI XOÀI", CENTER_X - 32f, BAR_Y + BAR_HEIGHT + 28f);

        if (active && pendingBlock != null) {
            font.setColor(Color.GOLD);
            font.draw(batch, "Giá: " + pendingBlock.getPrice() + " G", CENTER_X - 38f, BAR_Y - 14f);
        }
    }
}
