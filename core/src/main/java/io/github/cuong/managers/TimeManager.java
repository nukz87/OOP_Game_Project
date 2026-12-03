package io.github.cuong.managers;

public class TimeManager {
    public int currentDay = 1;
    public float currentHour = 6.0f;
    private final float DAY_END = 22.0f;

    private final float TIME_SPEED = 0.0222f;

    public void update(float delta) {
        currentHour += TIME_SPEED * delta;

        if (currentHour > DAY_END) {
            advanceToNextDay();
        }
    }

    private void advanceToNextDay() {
        currentDay++;
        currentHour = 6.0f;
    }

    public String getFormattedTime() {
        int hours = (int) currentHour;
        int minutes = (int) ((currentHour - hours) * 60);
        return String.format("%02d:%02d", hours, minutes);
    }

}
