package io.github.cuong.schedule.model;

public class SubjectGrade {
    private final int subjectIndex;
    private final String subjectName;
    private final String shortName;
    private CourseGrade grade;

    public SubjectGrade(int subjectIndex, String subjectName, String shortName) {
        this.subjectIndex = subjectIndex;
        this.subjectName = subjectName;
        this.shortName = shortName;
        this.grade = CourseGrade.D;
    }

    public int getSubjectIndex() { return subjectIndex; }
    public String getSubjectName() { return subjectName; }
    public String getShortName() { return shortName; }
    public CourseGrade getGrade() { return grade; }
    public boolean isMaxGrade() { return grade.isMax(); }

    public boolean increaseGrade() {
        if (grade.isMax()) {
            return false;
        }
        grade = grade.next();
        return true;
    }

    public boolean decreaseGrade() {
        if (grade.isMin()) {
            return false;
        }
        grade = grade.previous();
        return true;
    }
}