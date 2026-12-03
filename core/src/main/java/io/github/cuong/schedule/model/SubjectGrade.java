package io.github.cuong.schedule.model;

public class SubjectGrade {
    private final int subjectIndex;
    private final String subjectName;
    private final String shortName;
    // So tin chi cua mon hoc dung lam trong so tinh GPA
    private final int credits;
    private CourseGrade grade;

    public SubjectGrade(int subjectIndex, String subjectName, String shortName, int credits) {
        this.subjectIndex = subjectIndex;
        this.subjectName = subjectName;
        this.shortName = shortName;
        this.credits = credits;
        this.grade = CourseGrade.D;
    }

    public int getSubjectIndex() { return subjectIndex; }
    public String getSubjectName() { return subjectName; }
    public String getShortName() { return shortName; }
    public int getCredits() { return credits; }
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