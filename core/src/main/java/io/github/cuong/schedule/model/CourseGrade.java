package io.github.cuong.schedule.model;

/**
 * Cac muc diem hoc phan theo thu tu tang dan: D -> C -> C+ -> B -> B+ -> A.
 */
public enum CourseGrade {
    D("D"),
    C("C"),
    C_PLUS("C+"),
    B("B"),
    B_PLUS("B+"),
    A("A");

    // Chuoi hien thi cua bac diem ("D", "C", "C+", ...)
    private final String label;

    CourseGrade(String label) {
        this.label = label;
    }

    // Lay ten bac diem de hien thi len UI
    public String getLabel() {
        return label;
    }

    // Kiem tra da dat muc diem cao nhat (A) chua
    public boolean isMax() {
        return this == A;
    }

    // Tra ve bac diem ke tiep khi mua tai lieu (giu nguyen neu da la A)
    public CourseGrade next() {
        CourseGrade[] values = values();
        int idx = ordinal();
        if (idx + 1 < values.length) {
            return values[idx + 1];
        }
        return this;
    }
}
