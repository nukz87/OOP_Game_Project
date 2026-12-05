package io.github.cuong.entities;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Intersector.MinimumTranslationVector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import io.github.cuong.schedule.model.ScheduleManager;
import io.github.cuong.schedule.model.SubjectGrade;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Player {
    public Vector2 position;
    public float width = 64f;
    public float height = 64f;

    // 2. Tốc độ và thể lực
    private final float WALK_SPEED = 150f;
    private final float RUN_SPEED = 280f;

    public float maxStamina = 100f;
    public float currentStamina = 100f;
    public float currentCooldown = 0f;
    private final float STAMINA_DRAIN = 30f;
    private final float STAMINA_RECOVER = 15f;
    private final float COOLDOWN_RUNNING = 2f;
    public boolean isRunning = false;

    public int gold = 0;
    public static final int MAX_HEARTS = 3;
    private int hearts = MAX_HEARTS;
    public int inventoryTemplateIndex = 0;
    private static final float IDLE_TRIGGER_DELAY = 7f;

    public Rectangle hitbox;
    private final MinimumTranslationVector mtv;
    public PlayerState state = PlayerState.BASE;
    public Direction4 facingDirection = Direction4.DOWN;
    private float stationaryTimer = 0f;
    private final PlayerAnimator animator;
    // Bang diem thi cua 6 mon hoc (tat ca bat dau tu muc D)
    private final List<SubjectGrade> subjectGrades = new ArrayList<>();
    private ScheduleManager scheduleManager;

    public Player(float startX, float startY) {
        this.position = new Vector2(startX, startY);
        this.hitbox = new Rectangle(position.x, position.y, width, height);
        this.animator = new PlayerAnimator();
        this.mtv = new MinimumTranslationVector();
        initSubjectGrades();
    }

    // Khoi tao diem D cho tung mon trong ScheduleManager.SUBJECTS
    private void initSubjectGrades() {
        subjectGrades.clear();
        for (int i = 0; i < ScheduleManager.SUBJECTS.length; i++) {
            ScheduleManager.SubjectInfo info = ScheduleManager.SUBJECTS[i];
            subjectGrades.add(new SubjectGrade(i, info.name, info.shortName, info.credits));
        }
    }

    public void setScheduleManager(ScheduleManager scheduleManager) {
        this.scheduleManager = scheduleManager;
    }

    // Tinh GPA co trong so theo so tin chi cua cac mon da dang ky trong thoi khoa bieu
    public float getGpa() {
        int totalCredits = 0;
        float weightedSum = 0f;
        for (SubjectGrade sg : getSubjectGrades()) {
            totalCredits += sg.getCredits();
            weightedSum += sg.getGrade().getGpaPoint() * sg.getCredits();
        }
        return totalCredits > 0 ? (weightedSum / totalCredits) : 0f;
    }

    // Tong so tin chi cua cac mon da dang ky
    public int getTotalCredits() {
        int total = 0;
        for (SubjectGrade sg : getSubjectGrades()) {
            total += sg.getCredits();
        }
        return total;
    }

    // Xep loai hoc luc theo GPA
    public String getAcademicRank() {
        float gpa = getGpa();
        if (gpa >= 3.6f) return "Xuất sắc";
        if (gpa >= 3.2f) return "Giỏi";
        if (gpa >= 2.5f) return "Khá";
        if (gpa >= 2.0f) return "Trung bình";
        return "Trung bình yếu";
    }

    // Lay danh sach diem cac mon da dang ky trong thoi khoa bieu
    public List<SubjectGrade> getSubjectGrades() {
        if (scheduleManager == null) {
            return Collections.unmodifiableList(subjectGrades);
        }
        List<SubjectGrade> registered = new ArrayList<>();
        for (SubjectGrade sg : subjectGrades) {
            if (scheduleManager.isSubjectPlaced(sg.getSubjectIndex())) {
                registered.add(sg);
            }
        }
        return Collections.unmodifiableList(registered);
    }

    // Lay doi tuong diem cua 1 mon theo chi so
    public SubjectGrade getSubjectGrade(int subjectIndex) {
        if (subjectIndex < 0 || subjectIndex >= subjectGrades.size()) {
            return null;
        }
        return subjectGrades.get(subjectIndex);
    }

    public void update(float delta, List<Rectangle> obstacles, List<Polygon> polyObstacles) {
        handleMovement(delta, obstacles, polyObstacles);
        handleStamina(delta);
        hitbox.setPosition(position.x, position.y);
        animator.update(delta, state, facingDirection);
        if (state == PlayerState.IDLE && animator.isIdleFinished()) {
            state = PlayerState.BASE;
            stationaryTimer = 0f;
        }
    }

    private void handleMovement(float delta, List<Rectangle> obstacles, List<Polygon> polyObstacles) {
        float moveX = 0f;
        float moveY = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.W))
            moveY += 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.S))
            moveY -= 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.A))
            moveX -= 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.D))
            moveX += 1f;

        boolean isMoving = (moveX != 0 || moveY != 0);

        boolean shiftPressed = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT);
        isRunning = shiftPressed && isMoving && (currentStamina > 0) && (currentCooldown == 0);

        if (isMoving) {
            Vector2 direction = new Vector2(moveX, moveY).nor();
            float currentSpeed = isRunning ? RUN_SPEED : WALK_SPEED;

            float oldX = position.x;
            float oldY = position.y;

            position.x += direction.x * currentSpeed * delta;
            
            hitbox.setPosition(position.x, position.y);

            for (Rectangle obstacle : obstacles) {
                if (hitbox.overlaps(obstacle)) {
                    position.x = oldX;
                    hitbox.setPosition(position.x, position.y);
                    break;
                }
            }

            position.y += direction.y * currentSpeed * delta;
            hitbox.setPosition(position.x, position.y);

            for (Rectangle obstacle : obstacles) {
                if (hitbox.overlaps(obstacle)) {
                    position.y = oldY;
                    hitbox.setPosition(position.x, position.y);
                    break;
                }
            }

            resolvePolygonCollisions(polyObstacles);

            stationaryTimer = 0f;
            facingDirection = Direction4.fromVector(moveX, moveY);
            state = isRunning ? PlayerState.RUN : PlayerState.WALK;
        } else if (state == PlayerState.WALK || state == PlayerState.RUN) {
            state = PlayerState.BASE;
            stationaryTimer = 0f;
        } else if (state == PlayerState.BASE) {
            stationaryTimer += delta;
            if (stationaryTimer >= IDLE_TRIGGER_DELAY) {
                state = PlayerState.IDLE;
                stationaryTimer = 0f;
            }
        }
    }

    private void resolvePolygonCollisions(List<Polygon> polyObstacles) {
        for (Polygon wall : polyObstacles) {
            Polygon playerPoly = rectToPolygon(hitbox);

            if (Intersector.overlapConvexPolygons(playerPoly, wall, mtv)) {
                position.x += mtv.normal.x * mtv.depth;
                position.y += mtv.normal.y * mtv.depth;
                hitbox.setPosition(position.x, position.y);
            }
        }
    }

    private Polygon rectToPolygon(Rectangle r) {
        return new Polygon(new float[]{
            r.x, r.y,
            r.x + r.width, r.y,
            r.x + r.width, r.y + r.height,
            r.x, r.y + r.height
        });
    }

    public void recoverStamina(float delta) {
        isRunning = false;
        handleStamina(delta);
    }

    private void handleStamina(float delta) {
        if (isRunning) {
            currentStamina -= STAMINA_DRAIN * delta;
            if (currentStamina < 0) {
                currentStamina = 0;
                currentCooldown = COOLDOWN_RUNNING;
            }
        } else {
            if (currentCooldown > 0) {
                currentCooldown -= delta;
                if (currentCooldown < 0)
                    currentCooldown = 0;
            } else {
                if (currentStamina < maxStamina) {
                    currentStamina += STAMINA_RECOVER * delta;
                    if (currentStamina > maxStamina)
                        currentStamina = maxStamina;
                }
            }
        }
    }

    public int getHearts() {
        return hearts;
    }

    /**
     * Giảm 1 tim khi bỏ lỡ điểm danh lớp học.
     */
    public void loseHeart() {
        if (hearts > 0) {
            hearts--;
        }
    }

    public boolean hasLostAllHearts() {
        return hearts <= 0;
    }

    public int getInventoryTemplateIndex() {
        return inventoryTemplateIndex;
    }

    public void setInventoryTemplateIndex(int inventoryTemplateIndex) {
        this.inventoryTemplateIndex = inventoryTemplateIndex;
    }

    public void render(SpriteBatch batch) {
        TextureRegion frame = animator.getCurrentFrame();
        if (frame != null) {
            batch.draw(frame, position.x, position.y, width, height);
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        if (!animator.hasLoadedFrames() || animator.getCurrentFrame() == null) {
            shapeRenderer.setColor(0.2f, 0.6f, 1f, 1f);
            shapeRenderer.rect(position.x, position.y, width, height);
        }

        float barWidth = 32f;
        float barHeight = 4f;
        float staminaPercent = currentStamina / maxStamina;

        shapeRenderer.setColor(0.3f, 0.3f, 0.3f, 1f);
        shapeRenderer.rect(position.x + 16f, position.y + height + 6, barWidth, barHeight);

        shapeRenderer.setColor(0.2f, 0.9f, 0.2f, 1f);
        shapeRenderer.rect(position.x + 16f, position.y + height + 6, barWidth * staminaPercent, barHeight);
    }

    public void dispose() {
        animator.dispose();
    }
}
