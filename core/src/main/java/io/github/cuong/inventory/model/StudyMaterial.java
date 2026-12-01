package io.github.cuong.inventory.model;

import com.badlogic.gdx.graphics.Color;

/**
 * Vat pham tai lieu on thi ban trong Tab 3 (TAI LIEU) cua Shop.
 */
public class StudyMaterial {
    // Chi so mon hoc tuong ung trong ScheduleManager.SUBJECTS (0..5)
    private final int subjectIndex;
    // Ten hien thi trong khung thong tin ben trai
    private final String name;
    // Gia vang moi lan mua tai lieu
    private final int price;
    // Mau o vuong tren ke (trung voi mau mon hoc)
    private final Color color;

    public StudyMaterial(int subjectIndex, String name, int price, Color color) {
        this.subjectIndex = subjectIndex;
        this.name = name;
        this.price = price;
        this.color = color;
    }

    public int getSubjectIndex() {
        return subjectIndex;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public Color getColor() {
        return color;
    }
}
