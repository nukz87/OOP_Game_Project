package io.github.cuong.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import io.github.cuong.entities.Player;
import io.github.cuong.schedule.model.CourseGrade;
import io.github.cuong.schedule.model.SubjectGrade;
import java.util.List;

/**
 * Hien thi nut [Y] BANG DIEM tren goc tren va popup Bang diem hoc phan.
 */
public class GradeOverlayView {
    private static final Color HUST_RED = new Color(0.78f, 0.06f, 0.18f, 1f);
    private static final Color HUST_DARK_RED = new Color(0.58f, 0.04f, 0.12f, 1f);
    private static final Color PANEL_BG = new Color(0.14f, 0.17f, 0.20f, 0.97f);
    private static final Color FRAME_BORDER = new Color(0.42f, 0.48f, 0.54f, 1f);
    private static final Color ROW_DARK = new Color(0.10f, 0.13f, 0.16f, 1f);
    private static final Color ROW_LIGHT = new Color(0.16f, 0.20f, 0.24f, 1f);
    private static final Color ROW_BORDER = new Color(0.26f, 0.31f, 0.36f, 1f);
    private static final Color HEADER_CYAN = new Color(0.45f, 0.85f, 0.95f, 1f);

    // Nut [Y] BANG DIEM dat ben trai nut [T] XEM TKB
    private final Rectangle toggleButton;
    // Khung popup o giua man hinh
    private final Rectangle popupBounds;
    // Nut [X] dong popup o goc phai thanh tieu de
    private final Rectangle closeButton;

    private final float headerHeight = 36f;
    private final float colHeaderHeight = 30f;
    private final float rowHeight = 36f;
    private final float footerHeight = 26f;
    private final GlyphLayout layout = new GlyphLayout();

    public GradeOverlayView(float worldWidth, float worldHeight) {
        toggleButton = new Rectangle(worldWidth - 388f, worldHeight - 44f, 118f, 32f);

        float w = 430f;
        float h = 330f;
        popupBounds = new Rectangle((worldWidth - w) / 2f, (worldHeight - h) / 2f, w, h);

        closeButton = new Rectangle(
                popupBounds.x + popupBounds.width - 38f,
                popupBounds.y + popupBounds.height - 31f,
                28f,
                26f);
    }

    // Ve nut bat/tat [Y] BANG DIEM
    public void drawToggleButtonShape(ShapeRenderer sr, boolean isOpen) {
        sr.setColor(isOpen ? Color.DARK_GRAY : HUST_RED);
        sr.rect(toggleButton.x, toggleButton.y, toggleButton.width, toggleButton.height);
    }

    public void drawToggleButtonText(SpriteBatch batch, BitmapFont font, boolean isOpen) {
        font.setColor(Color.WHITE);
        String label = isOpen ? "DONG DIEM" : "[Y] BANG DIEM";
        layout.setText(font, label);
        float tx = toggleButton.x + (toggleButton.width - layout.width) / 2f;
        float ty = toggleButton.y + (toggleButton.height + layout.height) / 2f;
        font.draw(batch, label, tx, ty);
    }

    // Ve nen popup, thanh tieu de do va 6 hang mon hoc (Filled)
    public void drawPopupShapes(ShapeRenderer sr, Player player) {
        // Lop phu toi phia sau popup
        sr.setColor(0f, 0f, 0f, 0.45f);
        sr.rect(0f, 0f, 800f, 480f);

        // Vien den ngoai cung + vien xam xanh + nen popup
        sr.setColor(Color.BLACK);
        sr.rect(popupBounds.x - 4f, popupBounds.y - 4f, popupBounds.width + 8f, popupBounds.height + 8f);
        sr.setColor(FRAME_BORDER);
        sr.rect(popupBounds.x - 2f, popupBounds.y - 2f, popupBounds.width + 4f, popupBounds.height + 4f);
        sr.setColor(PANEL_BG);
        sr.rect(popupBounds.x, popupBounds.y, popupBounds.width, popupBounds.height);

        // Thanh tieu de mau do o tren cung
        float headerY = popupBounds.y + popupBounds.height - headerHeight;
        sr.setColor(HUST_RED);
        sr.rect(popupBounds.x, headerY, popupBounds.width, headerHeight);

        // Nut [X] dong popup
        sr.setColor(HUST_DARK_RED);
        sr.rect(closeButton.x, closeButton.y, closeButton.width, closeButton.height);

        // Ve nen tung dong diem mon hoc
        List<SubjectGrade> grades = player.getSubjectGrades();
        float rowsTop = headerY - colHeaderHeight;
        float rowX = popupBounds.x + 14f;
        float rowW = popupBounds.width - 28f;

        for (int i = 0; i < grades.size(); i++) {
            float ry = rowsTop - (i + 1) * rowHeight + 4f;
            sr.setColor(i % 2 == 0 ? ROW_DARK : ROW_LIGHT);
            sr.rect(rowX, ry, rowW, rowHeight - 4f);
        }
    }

    // Ve duong vien cho popup va tung hang bang diem (Line)
    public void drawPopupBorders(ShapeRenderer sr, Player player) {
        float headerY = popupBounds.y + popupBounds.height - headerHeight;
        sr.setColor(Color.BLACK);
        sr.rect(popupBounds.x, popupBounds.y, popupBounds.width, popupBounds.height);
        sr.line(popupBounds.x, headerY, popupBounds.x + popupBounds.width, headerY);

        // Duong ke duoi hang tieu de cot
        float rowsTop = headerY - colHeaderHeight;
        sr.setColor(ROW_BORDER);
        sr.line(popupBounds.x + 14f, rowsTop + 2f, popupBounds.x + popupBounds.width - 14f, rowsTop + 2f);

        List<SubjectGrade> grades = player.getSubjectGrades();
        float rowX = popupBounds.x + 14f;
        float rowW = popupBounds.width - 28f;
        for (int i = 0; i < grades.size(); i++) {
            float ry = rowsTop - (i + 1) * rowHeight + 4f;
            sr.rect(rowX, ry, rowW, rowHeight - 4f);
        }
    }

    // Ve chu tieu de, ten mon hoc va bac diem hien tai (D -> A)
    public void drawPopupText(SpriteBatch batch, BitmapFont font, Player player) {
        float headerY = popupBounds.y + popupBounds.height - headerHeight;

        // Tieu de can giua thanh do
        font.setColor(Color.WHITE);
        String title = "BẢNG ĐIỂM HỌC PHẦN";
        layout.setText(font, title);
        font.draw(batch, title,
                popupBounds.x + (popupBounds.width - layout.width) / 2f,
                headerY + (headerHeight + layout.height) / 2f);

        // Chu [X] tren nut dong
        font.draw(batch, "[X]", closeButton.x + 3f, closeButton.y + 18f);

        // Hang tieu de 2 cot
        float colHeaderY = headerY - 10f;
        font.setColor(HEADER_CYAN);
        font.draw(batch, "TÊN MÔN HỌC", popupBounds.x + 24f, colHeaderY);

        String colRight = "ĐIỂM HIỆN TẠI";
        layout.setText(font, colRight);
        float colRightX = popupBounds.x + popupBounds.width - 24f - layout.width;
        font.draw(batch, colRight, colRightX, colHeaderY);

        // Danh sach 6 mon hoc va muc diem tuong ung cua nhan vat
        List<SubjectGrade> grades = player.getSubjectGrades();
        float rowsTop = headerY - colHeaderHeight;
        float gradeCenterX = colRightX + layout.width / 2f;

        for (int i = 0; i < grades.size(); i++) {
            SubjectGrade sg = grades.get(i);
            float ry = rowsTop - (i + 1) * rowHeight + 4f;
            float textY = ry + (rowHeight - 4f) / 2f + 5f;

            font.setColor(Color.WHITE);
            font.draw(batch, sg.getSubjectName(), popupBounds.x + 24f, textY);

            // To mau bac diem: A mau xanh la, B/B+ mau vang, C/C+ mau cam nhat, D mau do nhat
            CourseGrade g = sg.getGrade();
            font.setColor(getGradeColor(g));
            String gLabel = g.getLabel();
            layout.setText(font, gLabel);
            font.draw(batch, gLabel, gradeCenterX - layout.width / 2f, textY);
        }

        // Huong dan dong o goc duoi phai
        font.setColor(Color.LIGHT_GRAY);
        String hint = "[ESC] ĐÓNG";
        layout.setText(font, hint);
        font.draw(batch, hint,
                popupBounds.x + popupBounds.width - 20f - layout.width,
                popupBounds.y + footerHeight - 6f);
    }

    // Chon mau hien thi tuong ung voi tung bac diem hoc phan
    private Color getGradeColor(CourseGrade grade) {
        switch (grade) {
            case A:
                return Color.GREEN;
            case B_PLUS:
            case B:
                return Color.GOLD;
            case C_PLUS:
            case C:
                return Color.ORANGE;
            case D:
            default:
                return new Color(0.95f, 0.45f, 0.45f, 1f);
        }
    }

    // Kiem tra click vao nut [Y] BANG DIEM
    public boolean isToggleClicked(float x, float y) {
        return toggleButton.contains(x, y);
    }

    // Kiem tra click vao nut [X] dong popup
    public boolean isCloseClicked(float x, float y) {
        return closeButton.contains(x, y);
    }
}
