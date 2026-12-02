package io.github.cuong.managers;

import io.github.cuong.objects.ClassRoom;
import io.github.cuong.schedule.model.Session;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class ClassSession {
    public String subjectName;
    public Session sessionStart;
    public Session sessionEnd;
    public int dayTime;
    public ClassRoom room;
    public boolean isRunning;
    public TimeManager timeManager;

    public boolean isAttended = false; 

    private boolean showPrompt = false;
    private String promptMessage = "";

    List<Session> sessionArray = new ArrayList<>();

    public ClassSession(String subjectName, Session sessionStart, Session sessionEnd, int dayTime, ClassRoom room, TimeManager timeManager) {
        this.subjectName = subjectName;
        this.sessionStart = sessionStart;
        this.sessionEnd = sessionEnd;
        this.dayTime = dayTime;
        this.room = room;
        this.timeManager = timeManager;

        for (int i = sessionStart.sessionId; i <= sessionEnd.sessionId; i++) {
            sessionArray.add(Session.FIXED_SESSIONS[i - 1]);
        }
    }

    private void checkClassRunning() {
        if (dayTime == timeManager.currentDay && sessionStart.start <= timeManager.currentHour && sessionEnd.end >= timeManager.currentHour) {
            isRunning = true;
        }
    }

    private void checkClassAttended() {
        if (!isAttended && isRunning && room.isPlayerInRange && Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            isAttended = true;
        }
        if (isAttended && !isRunning) {
            isAttended = false;
        }
    }

    public void update(float delta) {
        isRunning = false;
        checkClassRunning();
        
        showPrompt = false;
        if (room.isPlayerInRange) {
            showPrompt = true;
        }

        // System.out.println("isRunning: " + isRunning + ", isPlayerInRange: " + room.isPlayerInRange + ", showPrompt: " + showPrompt);
        // System.out.println("Current Time: " + timeManager.getFormattedTime() + ", Current Day: " + timeManager.currentDay);
        // System.out.println("Class Session: " + subjectName + ", Start: " + sessionStart.start + ", End: " + sessionEnd.end + ", Day: " + dayTime);
        // System.out.println("isAttended: " + isAttended);

        checkClassAttended();
        if (!isRunning) {
            promptMessage = "Khong co lop hoc";
        }
        else if (isAttended) {
            promptMessage = "Da diem danh xong";
        }
        else {
            promptMessage = "[F] de diem danh";
        }
    }

    public void renderPrompt(SpriteBatch batch, BitmapFont font, float V_WIDTH) {
        if (showPrompt && !promptMessage.isEmpty()) {
            font.draw(batch, promptMessage, V_WIDTH/2f - 55f, 60f);
        }
    }
    
}
