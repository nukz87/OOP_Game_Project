package io.github.cuong.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.cuong.entities.Player;
import io.github.cuong.managers.TimeManager;
import io.github.cuong.schedule.model.CourseGrade;
import io.github.cuong.schedule.model.ScheduleManager;
import io.github.cuong.schedule.model.SubjectGrade;

import java.util.List;

/**
 * Handles the End-of-Day confirmation dialog ("Bạn có chắc chắn muốn kết thúc ngày?")
 * and the End-of-Day summary screen (grades, gold, hearts, and SPACE to advance).
 */
public class EndDayOverlayView {
    public enum State {
        NONE,
        CONFIRM,
        SUMMARY
    }

    private static final Color HUST_RED = new Color(0.78f, 0.06f, 0.18f, 1f);
    private static final Color BG_DARK = new Color(0.11f, 0.13f, 0.16f, 0.96f);
    private static final Color ROW_BG = new Color(0.15f, 0.18f, 0.22f, 1f);
    private static final Color BORDER_GRAY = new Color(0.28f, 0.32f, 0.38f, 1f);

    private State state = State.NONE;
    private int lastMissedCount = 0;

    private final Rectangle confirmBounds;
    private final Rectangle yesButton;
    private final Rectangle noButton;
    private final Rectangle summaryBounds;

    private final Vector2 touchPos = new Vector2();
    private final GlyphLayout layout = new GlyphLayout();

    public EndDayOverlayView(float worldWidth, float worldHeight) {
        float cw = 440f;
        float ch = 180f;
        confirmBounds = new Rectangle((worldWidth - cw) / 2f, (worldHeight - ch) / 2f, cw, ch);
        yesButton = new Rectangle(confirmBounds.x + 70f, confirmBounds.y + 32f, 130f, 40f);
        noButton = new Rectangle(confirmBounds.x + cw - 200f, confirmBounds.y + 32f, 130f, 40f);

        float sw = 560f;
        float sh = 420f;
        summaryBounds = new Rectangle((worldWidth - sw) / 2f, (worldHeight - sh) / 2f, sw, sh);
    }

    public boolean isOpen() {
        return state != State.NONE;
    }

    public void openConfirm() {
        this.state = State.CONFIRM;
        this.lastMissedCount = 0;
    }

    public void close() {
        this.state = State.NONE;
    }

    public void handleInput(Viewport uiViewport, Player player, ScheduleManager scheduleManager, TimeManager timeManager) {
        if (state == State.CONFIRM) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                state = State.NONE;
                return;
            }
            if (Gdx.input.justTouched()) {
                touchPos.set(Gdx.input.getX(), Gdx.input.getY());
                uiViewport.unproject(touchPos);
                if (yesButton.contains(touchPos.x, touchPos.y)) {
                    confirmEndDay(player, scheduleManager, timeManager);
                } else if (noButton.contains(touchPos.x, touchPos.y)) {
                    state = State.NONE;
                }
            }
        } else if (state == State.SUMMARY) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                timeManager.advanceToNextDay();
                state = State.NONE;
            }
        }
    }

    private void confirmEndDay(Player player, ScheduleManager scheduleManager, TimeManager timeManager) {
        if (scheduleManager != null && timeManager != null) {
            lastMissedCount = scheduleManager.penalizeUnattendedCoursesForDay(timeManager.currentDay, player);
        } else {
            lastMissedCount = 0;
        }
        state = State.SUMMARY;
    }

    public void render(ShapeRenderer sr, SpriteBatch batch, BitmapFont font,
                       Viewport uiViewport, Player player, TimeManager timeManager) {
        if (state == State.NONE) {
            return;
        }

        uiViewport.apply();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        sr.setProjectionMatrix(uiViewport.getCamera().combined);
        batch.setProjectionMatrix(uiViewport.getCamera().combined);

        if (state == State.CONFIRM) {
            renderConfirm(sr, batch, font, uiViewport);
        } else if (state == State.SUMMARY) {
            renderSummary(sr, batch, font, uiViewport, player, timeManager);
        }
    }

    private void renderConfirm(ShapeRenderer sr, SpriteBatch batch, BitmapFont font, Viewport uiViewport) {
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, 0.65f);
        sr.rect(0f, 0f, uiViewport.getWorldWidth(), uiViewport.getWorldHeight());

        sr.setColor(BG_DARK);
        sr.rect(confirmBounds.x, confirmBounds.y, confirmBounds.width, confirmBounds.height);
        sr.setColor(HUST_RED);
        sr.rect(confirmBounds.x, confirmBounds.y + confirmBounds.height - 38f, confirmBounds.width, 38f);

        sr.setColor(0.18f, 0.58f, 0.32f, 1f);
        sr.rect(yesButton.x, yesButton.y, yesButton.width, yesButton.height);
        sr.setColor(0.62f, 0.22f, 0.22f, 1f);
        sr.rect(noButton.x, noButton.y, noButton.width, noButton.height);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(Color.GOLD);
        sr.rect(confirmBounds.x, confirmBounds.y, confirmBounds.width, confirmBounds.height);
        sr.end();

        batch.begin();
        drawCentered(batch, font, "KẾT THÚC NGÀY", confirmBounds.x + confirmBounds.width / 2f,
                confirmBounds.y + confirmBounds.height - 13f, Color.WHITE);
        drawCentered(batch, font, "Bạn có chắc chắn muốn kết thúc ngày?",
                confirmBounds.x + confirmBounds.width / 2f, confirmBounds.y + 106f, Color.WHITE);
        drawCentered(batch, font, "Có", yesButton.x + yesButton.width / 2f, yesButton.y + 25f, Color.WHITE);
        drawCentered(batch, font, "Không", noButton.x + noButton.width / 2f, noButton.y + 25f, Color.WHITE);
        batch.end();
    }

    private void renderSummary(ShapeRenderer sr, SpriteBatch batch, BitmapFont font,
                               Viewport uiViewport, Player player, TimeManager timeManager) {
        List<SubjectGrade> grades = player.getSubjectGrades();
        float rowStartY = summaryBounds.y + summaryBounds.height - 102f;
        float rowH = 30f;
        float gap = 5f;

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, 0.72f);
        sr.rect(0f, 0f, uiViewport.getWorldWidth(), uiViewport.getWorldHeight());

        sr.setColor(BG_DARK);
        sr.rect(summaryBounds.x, summaryBounds.y, summaryBounds.width, summaryBounds.height);
        sr.setColor(HUST_RED);
        sr.rect(summaryBounds.x, summaryBounds.y + summaryBounds.height - 40f, summaryBounds.width, 40f);

        for (int i = 0; i < grades.size(); i++) {
            float ry = rowStartY - i * (rowH + gap);
            sr.setColor(ROW_BG);
            sr.rect(summaryBounds.x + 18f, ry, summaryBounds.width - 36f, rowH);
        }

        sr.setColor(0.08f, 0.10f, 0.13f, 1f);
        sr.rect(summaryBounds.x + 18f, summaryBounds.y + 44f, summaryBounds.width - 36f, 64f);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(Color.GOLD);
        sr.rect(summaryBounds.x, summaryBounds.y, summaryBounds.width, summaryBounds.height);
        sr.setColor(BORDER_GRAY);
        for (int i = 0; i < grades.size(); i++) {
            float ry = rowStartY - i * (rowH + gap);
            sr.rect(summaryBounds.x + 18f, ry, summaryBounds.width - 36f, rowH);
        }
        sr.setColor(0.85f, 0.68f, 0.22f, 1f);
        sr.rect(summaryBounds.x + 18f, summaryBounds.y + 44f, summaryBounds.width - 36f, 64f);
        sr.end();

        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, "TỔNG KẾT NGÀY " + timeManager.currentDay,
                summaryBounds.x + 20f, summaryBounds.y + summaryBounds.height - 13f);

        font.setColor(new Color(0.45f, 0.78f, 0.88f, 1f));
        font.draw(batch, "TÊN MÔN HỌC", summaryBounds.x + 30f, summaryBounds.y + summaryBounds.height - 52f);
        font.draw(batch, "ĐIỂM", summaryBounds.x + summaryBounds.width - 78f, summaryBounds.y + summaryBounds.height - 52f);

        for (int i = 0; i < grades.size(); i++) {
            SubjectGrade sg = grades.get(i);
            float ry = rowStartY - i * (rowH + gap);

            font.setColor(Color.WHITE);
            font.draw(batch, sg.getSubjectName() + " (" + sg.getCredits() + " TC)", summaryBounds.x + 30f, ry + 20f);

            CourseGrade grade = sg.getGrade();
            font.setColor(getGradeColor(grade));
            font.draw(batch, grade.getLabel(), summaryBounds.x + summaryBounds.width - 68f, ry + 20f);
        }

        // GPA, Gold, Hearts
        String gpaText = String.format(java.util.Locale.US, "GPA: %.2f (%s)", player.getGpa(), player.getAcademicRank());
        font.setColor(Color.CYAN);
        font.draw(batch, gpaText, summaryBounds.x + 30f, summaryBounds.y + 96f);

        font.setColor(Color.GOLD);
        font.draw(batch, "Tiền hiện có: " + player.gold + " G", summaryBounds.x + 30f, summaryBounds.y + 70f);

        font.setColor(new Color(1f, 0.42f, 0.48f, 1f));
        String heartText = "Mạng hiện có: " + player.getHearts() + " / " + Player.MAX_HEARTS;
        if (lastMissedCount > 0) {
            heartText += " (-" + lastMissedCount + " do bỏ tiết)";
        }
        font.draw(batch, heartText, summaryBounds.x + 250f, summaryBounds.y + 70f);

        drawCentered(batch, font, "[SPACE] Sang ngày tiếp theo",
                summaryBounds.x + summaryBounds.width / 2f, summaryBounds.y + 26f, Color.YELLOW);
        batch.end();
    }

    private Color getGradeColor(CourseGrade grade) {
        switch (grade) {
            case A:
                return new Color(0.22f, 0.85f, 0.42f, 1f);
            case B_PLUS:
            case B:
                return new Color(0.30f, 0.72f, 0.95f, 1f);
            case C_PLUS:
            case C:
                return new Color(0.96f, 0.76f, 0.24f, 1f);
            default:
                return new Color(0.92f, 0.32f, 0.32f, 1f);
        }
    }

    private void drawCentered(SpriteBatch batch, BitmapFont font, String text, float centerX, float y, Color color) {
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, layout, centerX - layout.width / 2f, y);
    }
}
