package io.github.cuong.schedule.model;

import io.github.cuong.managers.TimeManager;
import io.github.cuong.objects.ClassRoom;

public class CourseSession {
    public enum SessionEvent {
        NONE,
        STARTED,
        MISSED
    }

    private int dayTime;
    private String sessionTime;
    private String subjectName;
    private Session startSession;
    private Session endSession;
    public ClassRoom location;
    public int room;

    public boolean isRunning;
    public boolean isAttended = false;
    private boolean startNotified = false;
    private boolean missedProcessed = false;

    public CourseSession(int day, String sessionTime, String subjectName,
                         int startPeriod, int endPeriod, ClassRoom location, int room) {
        this.dayTime = day;
        this.sessionTime = sessionTime;
        this.subjectName = subjectName;
        this.startSession = Session.FIXED_SESSIONS[startPeriod - 1];
        this.endSession = Session.FIXED_SESSIONS[endPeriod - 1];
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
        this.startSession = Session.FIXED_SESSIONS[startPeriod - 1];
        this.endSession = Session.FIXED_SESSIONS[endPeriod - 1];
    }

    public String getRoomText() {
        return location.nameRoom + "-" + room;
    }

    public String getPeriodText() {
        return "Tiết " + startSession.sessionId + " - " + endSession.sessionId
                + " (" + (endSession.sessionId - startSession.sessionId + 1) + " tiết)";
    }

    public boolean isCurrentlyActive(TimeManager timeManager) {
        return dayTime == timeManager.currentDay
                && startSession.start <= timeManager.currentHour
                && endSession.end >= timeManager.currentHour;
    }

    public boolean isMissedProcessed() {
        return missedProcessed;
    }

    public void markMissedProcessed() {
        this.missedProcessed = true;
    }

    public SessionEvent updateAndCheckEvent(TimeManager timeManager) {
        boolean wasRunning = isRunning;
        isRunning = isCurrentlyActive(timeManager);

        // 1. Vừa tới giờ bắt đầu môn học
        if (isRunning && !wasRunning && !startNotified) {
            startNotified = true;
            return SessionEvent.STARTED;
        }

        // 2. Đã qua giờ kết thúc môn học (trong ngày hoặc sang ngày mới) mà chưa điểm danh
        boolean isPastEnd = (timeManager.currentDay > dayTime)
                || (timeManager.currentDay == dayTime && timeManager.currentHour > endSession.end);

        if (isPastEnd && !isAttended && !missedProcessed) {
            missedProcessed = true;
            return SessionEvent.MISSED;
        }

        return SessionEvent.NONE;
    }
}