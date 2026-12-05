package io.github.cuong.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.Color;
import java.util.List;
import java.util.ArrayList;
import java.lang.Math;

public class Guard {
    public Vector2 position;
    public Rectangle hitbox;
    public float width = 64f;
    public float height = 64f;

    public float currentSpeed;
    private float speedWalk = 80f;
    private float speedChase = 200f;

    private List<Vector2> pointList;
    private Vector2 currentTargetX;
    private float radiusDetect = 150f;
    public boolean playerCatched = false;
    private Circle detectRange;
    private float timeChasing = 0f;
    private Rectangle guardRange;

    private enum State {
        WALK,
        CHASE
    };

    private State currentState = State.WALK;
    private Direction4 facingDirection = Direction4.DOWN;
    private final CharacterAnimator animator;

    public Guard(float positionX, float positionY, List<Vector2> guardPath, Rectangle guardRange) {
        this.position = new Vector2(positionX, positionY);
        this.animator = new CharacterAnimator("guard");
        this.hitbox = new Rectangle(positionX, positionY, width, height);
        this.currentTargetX = new Vector2(positionX, positionY);
        this.detectRange = new Circle(positionX + width / 2f, positionY + height / 2f, radiusDetect);
        this.pointList = guardPath;
        this.guardRange = guardRange;
    }

    public void update(float delta, Player player) {
        update(delta, player, false);
    }

    public void update(float delta, Player player, boolean isHarvesting) {
        playerCatched = false;
        hitbox.setPosition(position.x, position.y);
        detectRange.setPosition(position.x + width / 2f, position.y + height / 2f);

        boolean shouldChase = isHarvesting
                && Intersector.overlaps(detectRange, player.hitbox)
                && player.hitbox.overlaps(guardRange);
        
        boolean playerChasing = Intersector.overlaps(detectRange, player.hitbox)
                                && player.hitbox.overlaps(guardRange);
            
        if (timeChasing != 0f) timeChasing -= delta;
        if (currentState == State.WALK) {
            handleWalkMovement(delta);

            if (shouldChase) {
                currentState = State.CHASE;
                currentTargetX = player.position;
                timeChasing = 2f;
            }
        } else {
            handleChaseMovement(delta, player);

            if (!playerChasing || timeChasing <= 0f) {
                currentState = State.WALK;
                timeChasing = 0f;
            }

            if (hitbox.overlaps(player.hitbox)) {
                catchPlayer(player);
                timeChasing = 0f;
            }
        }
        //System.out.println(timeChasing);

        Vector2 dir = new Vector2(currentTargetX).sub(this.position);
        dir.nor();
        position.x += dir.x * currentSpeed * delta;
        position.y += dir.y * currentSpeed * delta;

        if (!dir.isZero()) {
            facingDirection = Direction4.fromVector(dir.x, dir.y);
        }
        PlayerState animState = (currentState == State.CHASE) ? PlayerState.RUN : PlayerState.WALK;
        animator.update(delta, animState, facingDirection);
    }

    private void handleWalkMovement(float delta) {
        currentSpeed = speedWalk;

        int checkTargetPoint = -1;
        int minDist = 0;
        for (int i = 0; i < pointList.size(); i++) {
            Vector2 point = new Vector2(pointList.get(i));
            if (currentTargetX.equals(point)) {
                checkTargetPoint = i;
                break;
            }
            if (currentTargetX.dst(point) < currentTargetX.dst(pointList.get(minDist)))
                minDist = i;
        }

        if (checkTargetPoint == -1) {
            currentTargetX = pointList.get(minDist);
        } else {
            if (position.dst(currentTargetX) <= 5f) {
                if (checkTargetPoint == pointList.size() - 1)
                    currentTargetX = pointList.get(0);
                else
                    currentTargetX = pointList.get(checkTargetPoint + 1);
            }
        }

    }

    private void handleChaseMovement(float delta, Player player) {
        currentSpeed = speedChase;
        currentTargetX = player.position;
    }

    private void catchPlayer(Player player) {
        playerCatched = true;
        player.position.set(150f, 150f);
        player.hitbox.setPosition(player.position.x, player.position.y);
    }

    public boolean isPlayerDetected() {
        return currentState == State.CHASE;
    }

    public void render(SpriteBatch batch) {
        TextureRegion frame = animator.getCurrentFrame();
        if (frame != null) {
            batch.draw(frame, position.x, position.y, width, height);
        }
    }

    public void renderBody(ShapeRenderer shapeRenderer) {
        if (!animator.hasLoadedFrames() || animator.getCurrentFrame() == null) {
            shapeRenderer.setColor(Color.RED);
            shapeRenderer.rect(position.x, position.y, width, height);
        }
    }

    public void dispose() {
        animator.dispose();
    }

    public void renderDebug(ShapeRenderer shapeRenderer) {

        shapeRenderer.setColor(Color.CLEAR_WHITE);
        shapeRenderer.circle(position.x + width / 2f, position.y + height / 2f, radiusDetect);
    }
}
