package io.github.cuong.schedule.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import io.github.cuong.managers.TimeManager;
import io.github.cuong.objects.ClassRoom;
import io.github.cuong.schedule.model.CourseSession;
import io.github.cuong.schedule.model.ScheduleManager;

public class RoomSelectOverlayView {
    private static final Color HUST_RED = new Color(0.78f, 0.06f, 0.18f, 1f);
    private static final Color HUST_DARK_RED = new Color(0.58f, 0.04f, 0.12f, 1f);
    private static final Color BG_WHITE = new Color(0.97f, 0.97f, 0.98f, 0.98f);
    private static final Color ROOM_IDLE = new Color(0.90f, 0.91f, 0.94f, 1f);
    private static final Color ROOM_ACTIVE = new Color(0.16f, 0.65f, 0.32f, 1f);
    private static final Color ROOM_ATTENDED = new Color(0.24f, 0.56f, 0.84f, 1f);

    private final Rectangle popupBounds;
    private final Rectangle closeButton;
    private final Rectangle[] roomButtons = new Rectangle[ScheduleManager.ROOM_NUMBERS.length];
    private final GlyphLayout layout = new GlyphLayout();

    public RoomSelectOverlayView(float worldWidth, float worldHeight) {
        float w = 560f;
        float h = 370f;
        popupBounds = new Rectangle((worldWidth - w) / 2f, (worldHeight - h) / 2f, w, h);
        closeButton = new Rectangle(popupBounds.x + w - 126f, popupBounds.y + h - 32f, 114f, 24f);

        float padX = 20f;
        float gapX = 10f;
        float gapY = 10f;
        float btnW = (w - padX * 2f - gapX * 4f) / 5f;
        float btnH = 44f;
        // Đỉnh hàng nút đầu tiên nằm dưới header (40px) và dòng hướng dẫn (34px)
        float firstRowBottomY = popupBounds.y + h - 74f - btnH;

        for (int idx = 0; idx < ScheduleManager.ROOM_NUMBERS.length; idx++) {
            int row = idx / 5;
            int col = idx % 5;
            float bx = popupBounds.x + padX + col * (btnW + gapX);
            float by = firstRowBottomY - row * (btnH + gapY);
            roomButtons[idx] = new Rectangle(bx, by, btnW, btnH);
        }
    }

    public int getClickedRoom(float x, float y) {
        for (int i = 0; i < roomButtons.length; i++) {
            if (roomButtons[i].contains(x, y)) {
                return ScheduleManager.ROOM_NUMBERS[i];
            }
        }
        return -1;
    }

    public boolean isCloseClicked(float x, float y) {
        return closeButton.contains(x, y);
    }

    private CourseSession findActiveSessionAt(ScheduleManager manager, ClassRoom building, int room, TimeManager timeManager) {
        Array<CourseSession> sessions = manager.getSessions();
        for (int i = 0; i < sessions.size; i++) {
            CourseSession cs = sessions.get(i);
            if (cs.getLocation() == building && cs.getRoom() == room && cs.isCurrentlyActive(timeManager)) {
                return cs;
            }
        }
        return null;
    }

    public void drawShapes(ShapeRenderer sr, ClassRoom building, ScheduleManager manager, TimeManager timeManager) {
        sr.setColor(BG_WHITE);
        sr.rect(popupBounds.x, popupBounds.y, popupBounds.width, popupBounds.height);

        sr.setColor(HUST_RED);
        sr.rect(popupBounds.x, popupBounds.y + popupBounds.height - 40f, popupBounds.width, 40f);

        sr.setColor(HUST_DARK_RED);
        sr.rect(closeButton.x, closeButton.y, closeButton.width, closeButton.height);

        for (int i = 0; i < roomButtons.length; i++) {
            int room = ScheduleManager.ROOM_NUMBERS[i];
            CourseSession active = findActiveSessionAt(manager, building, room, timeManager);
            if (active != null) {
                sr.setColor(active.isAttended ? ROOM_ATTENDED : ROOM_ACTIVE);
            } else {
                sr.setColor(ROOM_IDLE);
            }
            Rectangle r = roomButtons[i];
            sr.rect(r.x, r.y, r.width, r.height);
        }
    }

    public void drawBorders(ShapeRenderer sr) {
        sr.setColor(HUST_RED);
        sr.rect(popupBounds.x, popupBounds.y, popupBounds.width, popupBounds.height);
        sr.setColor(0.75f, 0.77f, 0.82f, 1f);
        for (Rectangle r : roomButtons) {
            sr.rect(r.x, r.y, r.width, r.height);
        }
    }

    public void drawText(SpriteBatch batch, BitmapFont font, ClassRoom building, ScheduleManager manager, TimeManager timeManager) {
        float prevScaleX = font.getData().scaleX;
        float prevScaleY = font.getData().scaleY;

        font.setColor(Color.WHITE);
        font.draw(batch, "TÒA " + building.nameRoom + " - CHỌN PHÒNG ĐIỂM DANH", popupBounds.x + 14f, popupBounds.y + popupBounds.height - 13f);

        layout.setText(font, "[F/ESC] ĐÓNG");
        font.draw(batch, layout,
                closeButton.x + (closeButton.width - layout.width) / 2f,
                closeButton.y + (closeButton.height + layout.height) / 2f);

        font.getData().setScale(prevScaleX * 0.85f, prevScaleY * 0.85f);
        font.setColor(Color.DARK_GRAY);
        font.draw(batch, "Bấm vào phòng đang có ca học của bạn để thực hiện điểm danh:", popupBounds.x + 20f, popupBounds.y + popupBounds.height - 50f);

        for (int i = 0; i < roomButtons.length; i++) {
            int room = ScheduleManager.ROOM_NUMBERS[i];
            Rectangle r = roomButtons[i];
            CourseSession active = findActiveSessionAt(manager, building, room, timeManager);

            String label = building.nameRoom + "-" + room;
            font.setColor(active != null ? Color.WHITE : Color.DARK_GRAY);
            layout.setText(font, label);
            font.draw(batch, layout,
                    r.x + (r.width - layout.width) / 2f,
                    r.y + (r.height + layout.height) / 2f + (active != null ? 5f : 0f));

            if (active != null) {
                String tag = active.isAttended ? "[Đã ĐD]" : "[Đang học]";
                layout.setText(font, tag);
                font.draw(batch, layout,
                        r.x + (r.width - layout.width) / 2f,
                        r.y + 13f);
            }
        }

        font.getData().setScale(prevScaleX, prevScaleY);
    }
}