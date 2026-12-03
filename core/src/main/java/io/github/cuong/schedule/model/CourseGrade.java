package io.github.cuong.schedule.model;

public enum CourseGrade {
    D("D", 1.0f),
    C("C", 2.0f),
    C_PLUS("C+", 2.5f),
    B("B", 3.0f),
    B_PLUS("B+", 3.5f),
    A("A", 4.0f);

    private final String label;
    // Diem quy doi thang 4.0 de tinh GPA
    private final float gpaPoint;

    CourseGrade(String label, float gpaPoint) {
        this.label = label;
        this.gpaPoint = gpaPoint;
    }

    public String getLabel() {
        return label;
    }

    public float getGpaPoint() {
        return gpaPoint;
    }

    public boolean isMax() {
        return this == A;
    }

    public boolean isMin() {
        return this == D;
    }

    public CourseGrade next() {
        CourseGrade[] values = values();
        int idx = ordinal();
        if (idx + 1 < values.length) {
            return values[idx + 1];
        }
        return this;
    }

    public CourseGrade previous() {
        CourseGrade[] values = values();
        int idx = ordinal();
        if (idx - 1 >= 0) {
            return values[idx - 1];
        }
        return this;
    }
}