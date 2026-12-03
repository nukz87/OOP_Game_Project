package io.github.cuong.schedule.model;

public enum CourseGrade {
    D("D"),
    C("C"),
    C_PLUS("C+"),
    B("B"),
    B_PLUS("B+"),
    A("A");

    private final String label;

    CourseGrade(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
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