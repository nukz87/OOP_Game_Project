package io.github.cuong.schedule.model;

public class Session {
    public int sessionId;
    public float start;
    public float end;

    public Session(int sessionId, float start, float end) {
        this.sessionId = sessionId;
        this.start = start;
        this.end = end;
    }

    private static String formatHour(float hourFloat) {
        int totalMinutes = Math.round(hourFloat * 60f);
        int h = totalMinutes / 60;
        int m = totalMinutes % 60;
        return h + ":" + (m < 10 ? "0" + m : m);
    }

    public String getTimeRangeText() {
        return formatHour(start) + "-" + formatHour(end);
    }

    public static final Session[] FIXED_SESSIONS = {
            new Session(1, 6 + 45/60f, 7 + 30/60f),
            new Session(2, 7 + 30/60f, 8 + 15/60f),
            new Session(3, 8 + 25/60f, 9 + 10/60f),
            new Session(4, 9 + 20/60f, 10 + 5/60f),
            new Session(5, 10 + 15/60f, 11 + 0/60f),
            new Session(6, 11 + 0/60f, 11 + 45/60f),
            new Session(7, 12 + 30/60f, 13 + 15/60f),
            new Session(8, 13 + 15/60f, 14 + 0/60f),
            new Session(9, 14 + 10/60f, 14 + 55/60f),
            new Session(10, 15 + 5/60f, 15 + 50/60f),
            new Session(11, 16 + 0/60f, 16 + 45/60f),
            new Session(12, 16 + 45/60f, 17 + 30/60f)
    };
}