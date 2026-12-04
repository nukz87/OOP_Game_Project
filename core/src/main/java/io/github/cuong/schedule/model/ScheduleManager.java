package io.github.cuong.schedule.model;

import java.util.List;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

import io.github.cuong.entities.Player;
import io.github.cuong.managers.AudioManager;
import io.github.cuong.managers.TimeManager;
import io.github.cuong.objects.ClassRoom;

public class ScheduleManager {
    public interface AttendanceListener {
        void onNotification(String message, Color color);
    }

    public static class SubjectInfo {
        public final String name;
        public final String shortName;
        public final int duration;
        public final Color badgeColor;
        public final int credits;

        public SubjectInfo(String name, String shortName, int duration, Color badgeColor, int credits) {
            this.name = name;
            this.shortName = shortName;
            this.duration = duration;
            this.badgeColor = badgeColor;
            this.credits = credits;
        }
    }

    public static final SubjectInfo[] SUBJECTS = {
            new SubjectInfo("Giải tích I", "Giải tích I", 3, new Color(0.55f, 0.72f, 0.25f, 1f), 4),
            new SubjectInfo("Đại số", "Đại số", 3, new Color(0.18f, 0.62f, 0.52f, 1f), 4),
            new SubjectInfo("OOP", "OOP", 3, new Color(0.24f, 0.56f, 0.84f, 1f), 3),
            new SubjectInfo("Xác suất Thống kê", "Xác suất TK", 2, new Color(0.32f, 0.68f, 0.42f, 1f), 2),
            new SubjectInfo("Triết học Mác - Lênin", "Triết Mác-Lênin", 2, new Color(0.54f, 0.36f, 0.76f, 1f), 3),
            new SubjectInfo("Pháp luật Đại cương", "PLDC", 2, new Color(0.84f, 0.44f, 0.22f, 1f), 2)
    };

    List<ClassRoom> buildingList;
    public static final int[] ROOM_NUMBERS = {
            101, 102, 103, 104, 105,
            201, 202, 203, 204, 205,
            301, 302, 303, 304, 305,
            401, 402, 403, 404, 405,
            501, 502, 503, 504, 505
    };

    private final Array<CourseSession> placedCourses;
    private final int maxSubjects;
    private boolean isConfirmed = false;

    public ScheduleManager(List<ClassRoom> buildingList) {
        this(buildingList, SUBJECTS.length);
    }

    public ScheduleManager(List<ClassRoom> buildingList, int maxSubjects) {
        this.placedCourses = new Array<>();
        this.buildingList = buildingList;
        this.maxSubjects = Math.max(1, Math.min(SUBJECTS.length, maxSubjects));
    }

    public void update(float delta, TimeManager timeManager) {
        update(delta, timeManager, null, null);
    }

    public void update(float delta, TimeManager timeManager, Player player, AttendanceListener listener) {
        if (!isConfirmed)
            return;

        for (CourseSession course : placedCourses) {
            CourseSession.SessionEvent event = course.updateAndCheckEvent(timeManager);
            if (event == CourseSession.SessionEvent.STARTED) {
                if (listener != null) {
                    listener.onNotification(
                            "Bắt đầu môn " + course.getSubjectName() + " tại phòng " + course.getRoomText() + "!",
                            new Color(0.25f, 0.85f, 1f, 1f));
                }
            } else if (event == CourseSession.SessionEvent.MISSED) {
                int subIdx = getSubjectIndexByName(course.getSubjectName());
                String gradeText = "";
                if (player != null) {
                    player.loseHeart();
                    AudioManager.getInstance().playSfx("lose_heart");
                    if (subIdx != -1) {
                        SubjectGrade sg = player.getSubjectGrade(subIdx);
                        if (sg != null) {
                            boolean decreased = sg.decreaseGrade();
                            gradeText = decreased
                                    ? " (Grade giảm còn " + sg.getGrade().getLabel() + ")"
                                    : " (Grade đang ở mức thấp nhất D)";
                        }
                    }
                }
                if (listener != null) {
                    listener.onNotification(
                            "Đã không điểm danh môn " + course.getSubjectName() + "!" + gradeText,
                            new Color(1f, 0.30f, 0.30f, 1f));
                }
            }
        }
    }

    // Kiểm tra và thực hiện điểm danh khi người chơi bấm chọn phòng trong tòa nhà
    public String tryAttendRoom(ClassRoom building, int roomNumber, TimeManager timeManager, boolean[] outSuccess) {
        outSuccess[0] = false;
        if (building == null)
            return "Không xác định được tòa nhà!";

        for (CourseSession cs : placedCourses) {
            if (cs.getLocation() == building && cs.getRoom() == roomNumber && cs.isCurrentlyActive(timeManager)) {
                if (cs.isAttended) {
                    outSuccess[0] = true;
                    return "Bạn đã điểm danh môn " + cs.getSubjectName() + " rồi!";
                }
                cs.isAttended = true;
                outSuccess[0] = true;
                return "Đã điểm danh môn " + cs.getSubjectName() + " (" + cs.getRoomText() + ")!";
            }
        }
        return "Hiện không có tiết học của bạn ở " + building.nameRoom + "-" + roomNumber + "!";
    }

    /**
     * Penalizes any courses scheduled for the given day that were not attended yet.
     * @return number of unattended courses penalized.
     */
    public int penalizeUnattendedCoursesForDay(int day, Player player) {
        int missedCount = 0;
        for (CourseSession cs : placedCourses) {
            if (cs.getDay() == day && !cs.isAttended && !cs.isMissedProcessed()) {
                cs.markMissedProcessed();
                missedCount++;
                if (player != null) {
                    player.loseHeart();
                }
            }
        }
        return missedCount;
    }

    public void clearAll() {
        placedCourses.clear();
    }

    public boolean canPlace(int subjectIdx, int day, int startPeriod) {
        if (subjectIdx < 0 || subjectIdx >= SUBJECTS.length)
            return false;
        if (day < 1 || day > 3)
            return false;

        int duration = SUBJECTS[subjectIdx].duration;
        int endPeriod = startPeriod + duration - 1;

        boolean validMorning = (startPeriod >= 1 && endPeriod <= 6);
        boolean validAfternoon = (startPeriod >= 7 && endPeriod <= 12);
        if (!validMorning && !validAfternoon)
            return false;

        String targetName = SUBJECTS[subjectIdx].name;
        if (!isSubjectPlaced(subjectIdx) && placedCourses.size >= maxSubjects) {
            return false;
        }
        for (int i = 0; i < placedCourses.size; i++) {
            CourseSession cs = placedCourses.get(i);
            if (cs.getSubjectName().equals(targetName))
                continue;
            if (cs.getDay() == day) {
                boolean overlap = !(endPeriod < cs.getStartPeriod().sessionId
                        || cs.getEndPeriod().sessionId < startPeriod);
                if (overlap)
                    return false;
            }
        }
        return true;
    }

    public boolean placeSubject(int subjectIdx, int day, int startPeriod) {
        if (!canPlace(subjectIdx, day, startPeriod))
            return false;

        SubjectInfo info = SUBJECTS[subjectIdx];
        ClassRoom loc = randomLoc();
        int room = randomRoom();

        for (int i = placedCourses.size - 1; i >= 0; i--) {
            if (placedCourses.get(i).getSubjectName().equals(info.name)) {
                loc = placedCourses.get(i).getLocation();
                room = placedCourses.get(i).getRoom();
                placedCourses.removeIndex(i);
            }
        }

        String sessionTime = (startPeriod <= 6) ? "Sáng" : "Chiều";
        int endPeriod = startPeriod + info.duration - 1;
        placedCourses.add(new CourseSession(day, sessionTime, info.name, startPeriod, endPeriod, loc, room));
        return true;
    }

    public void removeSubject(int subjectIdx) {
        if (subjectIdx < 0 || subjectIdx >= SUBJECTS.length)
            return;
        String targetName = SUBJECTS[subjectIdx].name;
        for (int i = placedCourses.size - 1; i >= 0; i--) {
            if (placedCourses.get(i).getSubjectName().equals(targetName)) {
                placedCourses.removeIndex(i);
            }
        }
    }

    public void autoGenerateValidSchedule() {
        clearAll();
        Array<Integer> order = new Array<>();
        for (int i = 0; i < SUBJECTS.length; i++)
            order.add(i);
        order.shuffle();

        for (int i = 0; i < order.size && placedCourses.size < maxSubjects; i++) {
            int subIdx = order.get(i);
            for (int attempt = 0; attempt < 50; attempt++) {
                int day = MathUtils.random(1, 3);
                int startPeriod = MathUtils.random(1, 12);
                if (placeSubject(subIdx, day, startPeriod)) {
                    break;
                }
            }
        }
    }

    public int getSubjectIndexByName(String name) {
        for (int i = 0; i < SUBJECTS.length; i++) {
            if (SUBJECTS[i].name.equals(name))
                return i;
        }
        return -1;
    }

    public boolean isSubjectPlaced(int subjectIdx) {
        String target = SUBJECTS[subjectIdx].name;
        for (int i = 0; i < placedCourses.size; i++) {
            if (placedCourses.get(i).getSubjectName().equals(target))
                return true;
        }
        return false;
    }

    public String validateSchedule() {
        if (placedCourses.size == 0) {
            return "Kéo tối đa " + maxSubjects + " môn vào lịch!";
        }
        return null;
    }

    public int getMaxSubjects() {
        return maxSubjects;
    }

    private ClassRoom randomLoc() {
        return buildingList.get(MathUtils.random(buildingList.size() - 1));
    }

    private int randomRoom() {
        return ROOM_NUMBERS[MathUtils.random(ROOM_NUMBERS.length - 1)];
    }

    public Array<CourseSession> getSessions() {
        return placedCourses;
    }

    public boolean isConfirmed() {
        return isConfirmed;
    }

    public void setConfirmed(boolean confirmed) {
        isConfirmed = confirmed;
    }
}