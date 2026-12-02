package io.github.cuong.schedule.model;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import io.github.cuong.managers.TimeManager;
import io.github.cuong.objects.ClassRoom;

public class CourseSession {
    private int dayTime;
    private String sessionTime;
    private String subjectName;
    private Session startSession;
    private Session endSession;
    public ClassRoom location;
    public int room;
    
    public boolean isRunning;
    public boolean isAttended = false; 
    private boolean showPrompt = false;

    public CourseSession(int day, String sessionTime, String subjectName,
                         int startPeriod, int endPeriod, ClassRoom location, int room) {
        this.dayTime = day;
        this.sessionTime = sessionTime;
        this.subjectName = subjectName;
        this.startSession = Session.FIXED_SESSIONS[startPeriod-1];
        this.endSession = Session.FIXED_SESSIONS[endPeriod-1];
        this.location = location;
        this.room = room;
    }

    public int getDay() { return dayTime; }
    public String getSessionTime() { return sessionTime; }
    public String getSubjectName() { return subjectName; }
    public Session getStartPeriod() { return startSession; }
    public Session getEndPeriod() { return endSession; }
    public ClassRoom getLocation() { return location; }
    public int getRoom() { return room; }

    public void setPeriods(int startPeriod, int endPeriod) {
        this.startSession = Session.FIXED_SESSIONS[startPeriod-1];
        this.endSession = Session.FIXED_SESSIONS[endPeriod-1];
    }

    public String getRoomText() {
        return location.nameRoom + "-" + room;
    }

    public String getPeriodText() {
        return "Tiết " + startSession.sessionId + " - " + endSession.sessionId + " (" + (endSession.sessionId - startSession.sessionId + 1) + " tiết)";
    }

    private void checkClassRunning(TimeManager timeManager) {
        if (dayTime == timeManager.currentDay && startSession.start <= timeManager.currentHour && endSession.end >= timeManager.currentHour) {
            isRunning = true;
        }
    }

    private void checkClassAttended() {
        if (!isAttended && isRunning && location.isPlayerInRange && Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            isAttended = true;
        }
        if (isAttended && !isRunning) {
            isAttended = false;
        }
    }

    public void update(float delta, TimeManager timeManager) {
        isRunning = false;
        checkClassRunning(timeManager);
        checkClassAttended();

        // System.out.println("isRunning: " + isRunning + ", isPlayerInRange: " + location.isPlayerInRange + ", showPrompt: " + showPrompt);
        // System.out.println("Current Time: " + timeManager.getFormattedTime() + ", Current Day: " + timeManager.currentDay);
        // System.out.println("Class Session: " + subjectName + ", Start: " + startSession.start + ", End: " + startSession.end + ", Day: " + dayTime);
        // System.out.println("isAttended: " + isAttended);
    }
}