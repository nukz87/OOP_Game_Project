package io.github.cuong.schedule.model;

/**
 * Luu diem thi hoc phan cua mot mon hoc, khoi tao mac dinh o muc D.
 */
public class SubjectGrade {
    // Vi tri mon trong ScheduleManager.SUBJECTS
    private final int subjectIndex;
    private final String subjectName;
    private final String shortName;
    // Diem hien tai cua mon (khoi tao mac dinh la D)
    private CourseGrade grade;

    public SubjectGrade(int subjectIndex, String subjectName, String shortName) {
        this.subjectIndex = subjectIndex;
        this.subjectName = subjectName;
        this.shortName = shortName;
        this.grade = CourseGrade.D;
    }

    public int getSubjectIndex() {
        return subjectIndex;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public String getShortName() {
        return shortName;
    }

    public CourseGrade getGrade() {
        return grade;
    }

    public boolean isMaxGrade() {
        return grade.isMax();
    }

    // Tang 1 bac diem khi mua thanh cong tai lieu (tra ve false neu da dat A)
    public boolean increaseGrade() {
        if (grade.isMax()) {
            return false;
        }
        grade = grade.next();
        return true;
    }
}
