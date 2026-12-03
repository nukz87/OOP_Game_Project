package io.github.cuong.ui;

import java.util.List;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

import io.github.cuong.entities.Player;
import io.github.cuong.schedule.model.CourseGrade;
import io.github.cuong.schedule.model.SubjectGrade;

public class GradeOverlayView {
    private static final Color HUST_RED = new Color(0.78f, 0.06f, 0.18f, 1f);
    private static final Color HUST_DARK_RED = new Color(0.58f, 0.04f, 0.12f, 1f);
    private static final Color BG_DARK = new Color(0.11f, 0.13f, 0.16f, 0.96f);
    private static final Color ROW_BG = new Color(0.15f, 0.18f, 0.22f, 1f);
    private static final Color BORDER_GRAY = new Color(0.28f, 0.32f, 0.38f, 1f);

    private final Rectangle toggleButton;
    private final Rectangle popupBounds;
    private final Rectangle closeButton;
    private final GlyphLayout layout = new GlyphLayout();

    public GradeOverlayView(float worldWidth, float worldHeight) {
        toggleButton = new Rectangle(worldWidth - 434f, worldHeight - 44f, 134f, 32f);

        float w = 520f;
        float h = 390f;
        popupBounds = new Rectangle((worldWidth - w) / 2f, (worldHeight - h) / 2f, w, h);
        closeButton = new Rectangle(
                popupBounds.x + popupBounds.width - 148f,
                popupBounds.y + popupBounds.height - 33f,
                136f,
                24f);
    }

    public boolean isToggleClicked(float x, float y) {
        return toggleButton.contains(x, y);
    }

    public boolean isCloseClicked(float x, float y) {
        return closeButton.contains(x, y);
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

    public void drawToggleButtonShape(ShapeRenderer sr, boolean isOpen) {
        float border = 3f;
        // Vien den pixel day 3px
        sr.setColor(Color.BLACK);
        sr.rect(toggleButton.x - border, toggleButton.y - border,
                toggleButton.width + border * 2f, toggleButton.height + border * 2f);

        // Nen nut ben trong
        sr.setColor(isOpen ? Color.DARK_GRAY : HUST_RED);
        sr.rect(toggleButton.x, toggleButton.y, toggleButton.width, toggleButton.height);
    }

    public void drawToggleButtonText(SpriteBatch batch, BitmapFont font, boolean isOpen) {
        font.setColor(Color.WHITE);
        String text = isOpen ? "[Y/ESC] ĐÓNG" : "[Y] BẢNG ĐIỂM";
        layout.setText(font, text);
        float tx = toggleButton.x + (toggleButton.width - layout.width) / 2f;
        float ty = toggleButton.y + (toggleButton.height + layout.height) / 2f;
        font.draw(batch, layout, tx, ty);
    }

    public void drawPopupShapes(ShapeRenderer sr, Player player) {
        sr.setColor(BG_DARK);
        sr.rect(popupBounds.x, popupBounds.y, popupBounds.width, popupBounds.height);

        sr.setColor(HUST_RED);
        sr.rect(popupBounds.x, popupBounds.y + popupBounds.height - 42f, popupBounds.width, 42f);

        sr.setColor(HUST_DARK_RED);
        sr.rect(closeButton.x, closeButton.y, closeButton.width, closeButton.height);

        List<SubjectGrade> grades = player.getSubjectGrades();
        float startY = popupBounds.y + popupBounds.height - 108f;
        float rowH = 34f;
        float gap = 6f;

        for (int i = 0; i < grades.size(); i++) {
            float ry = startY - i * (rowH + gap);
            sr.setColor(ROW_BG);
            sr.rect(popupBounds.x + 18f, ry, popupBounds.width - 36f, rowH);
        }

        // Nen khung tong ket GPA sinh vien o phia duoi
        sr.setColor(0.08f, 0.10f, 0.13f, 1f);
        sr.rect(popupBounds.x + 18f, popupBounds.y + 14f, popupBounds.width - 36f, 48f);
    }

    public void drawPopupBorders(ShapeRenderer sr, Player player) {
        sr.setColor(Color.BLACK);
        sr.rect(popupBounds.x, popupBounds.y, popupBounds.width, popupBounds.height);

        sr.setColor(BORDER_GRAY);
        List<SubjectGrade> grades = player.getSubjectGrades();
        float startY = popupBounds.y + popupBounds.height - 108f;
        float rowH = 34f;
        float gap = 6f;

        for (int i = 0; i < grades.size(); i++) {
            float ry = startY - i * (rowH + gap);
            sr.rect(popupBounds.x + 18f, ry, popupBounds.width - 36f, rowH);
        }

        // Vien vang cho khung tong ket GPA
        sr.setColor(0.85f, 0.68f, 0.22f, 1f);
        sr.rect(popupBounds.x + 18f, popupBounds.y + 14f, popupBounds.width - 36f, 48f);
    }

    // Chon mau hien thi cho gia tri GPA
    private Color getGpaColor(float gpa) {
        if (gpa >= 3.2f) {
            return new Color(0.22f, 0.85f, 0.42f, 1f);
        }
        if (gpa >= 2.5f) {
            return new Color(0.96f, 0.76f, 0.24f, 1f);
        }
        if (gpa >= 2.0f) {
            return Color.ORANGE;
        }
        return new Color(0.92f, 0.32f, 0.32f, 1f);
    }

    public void drawPopupText(SpriteBatch batch, BitmapFont font, Player player) {
        font.setColor(Color.WHITE);
        font.draw(batch, "BẢNG ĐIỂM HỌC PHẦN", popupBounds.x + 20f, popupBounds.y + popupBounds.height - 14f);

        layout.setText(font, "[Y/ESC] ĐÓNG");
        font.draw(batch, layout,
                closeButton.x + (closeButton.width - layout.width) / 2f,
                closeButton.y + (closeButton.height + layout.height) / 2f);

        font.setColor(new Color(0.45f, 0.78f, 0.88f, 1f));
        font.draw(batch, "TÊN MÔN HỌC", popupBounds.x + 30f, popupBounds.y + popupBounds.height - 54f);

        // Can le phai chuan cho tieu de cot diem de khong bi tran khung
        String colRightTitle = "ĐIỂM HỌC PHẦN HIỆN TẠI";
        layout.setText(font, colRightTitle);
        float colRightX = popupBounds.x + popupBounds.width - 28f - layout.width;
        float gradeCenterX = colRightX + layout.width / 2f;
        font.draw(batch, layout, colRightX, popupBounds.y + popupBounds.height - 54f);

        List<SubjectGrade> grades = player.getSubjectGrades();
        float startY = popupBounds.y + popupBounds.height - 108f;
        float rowH = 34f;
        float gap = 6f;

        for (int i = 0; i < grades.size(); i++) {
            SubjectGrade sg = grades.get(i);
            float ry = startY - i * (rowH + gap);

            font.setColor(Color.WHITE);
            font.draw(batch, sg.getSubjectName() + " (" + sg.getCredits() + " TC)", popupBounds.x + 30f, ry + 23f);

            CourseGrade grade = sg.getGrade();
            font.setColor(getGradeColor(grade));
            layout.setText(font, grade.getLabel());
            font.draw(batch, layout,
                    gradeCenterX - layout.width / 2f,
                    ry + 23f);
        }

        // Hien thi thong tin GPA sinh vien (tinh theo tin chi, bo chu thang 4.0)
        float gpa = player.getGpa();
        font.setColor(new Color(0.45f, 0.78f, 0.88f, 1f));
        font.draw(batch, "GPA SINH VIÊN", popupBounds.x + 30f, popupBounds.y + 52f);

        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "Xếp loại: " + player.getAcademicRank() + " (" + player.getTotalCredits() + " TC)",
                popupBounds.x + 30f, popupBounds.y + 31f);

        String gpaText = String.format(java.util.Locale.US, "%.2f", gpa);
        font.setColor(getGpaColor(gpa));
        layout.setText(font, gpaText);
        font.draw(batch, layout,
                popupBounds.x + popupBounds.width - 34f - layout.width,
                popupBounds.y + 44f);
    }
}