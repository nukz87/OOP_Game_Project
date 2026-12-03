package io.github.cuong.levels;

/**
 * Lưu trữ cấu hình và điều kiện qua màn cho từng cấp độ chơi.
 */
public class LevelConfig {
    private final int levelNumber;
    private final String title;
    private final String targetGrade;
    private final int requiredAttendance;
    private final int requiredKnowledge;
    private final int requiredExperience;
    private final int maxSubjects;
    private final int durationDays;
    private final boolean unlocked;

    public LevelConfig(int levelNumber, String title, String targetGrade,
                       int requiredAttendance, int requiredKnowledge, int requiredExperience,
                       int maxSubjects, int durationDays, boolean unlocked) {
        this.levelNumber = levelNumber;
        this.title = title;
        this.targetGrade = targetGrade;
        this.requiredAttendance = requiredAttendance;
        this.requiredKnowledge = requiredKnowledge;
        this.requiredExperience = requiredExperience;
        this.maxSubjects = maxSubjects;
        this.durationDays = durationDays;
        this.unlocked = unlocked;
    }

    /**
     * Khởi tạo danh sách cấu hình mặc định cho các màn chơi (Màn 1 mở khóa sẵn).
     */
    public static LevelConfig[] createDefaultLevels() {
        return new LevelConfig[] {
            new LevelConfig(1, "Kỳ thi nhập môn", "A A A", 8, 8, 8, 3, 3, true),
            new LevelConfig(2, "Học kỳ tăng tốc", "A", 10, 10, 10, 4, 3, false),
            new LevelConfig(3, "Trao đổi quốc tế", "A", 11, 12, 11, 4, 3, false),
            new LevelConfig(4, "Đồ án giữa kỳ", "A", 12, 13, 12, 5, 3, false),
            new LevelConfig(5, "Thực tập kỹ thuật", "A+", 13, 14, 13, 5, 3, false),
            new LevelConfig(6, "Ôn thi đại cương", "A+", 14, 15, 14, 6, 3, false),
            new LevelConfig(7, "Chạy deadline tốt nghiệp", "A+", 15, 16, 15, 6, 3, false)
        };
    }

    public static LevelConfig getLevel1() {
        return createDefaultLevels()[0];
    }

    public int getLevelNumber() { return levelNumber; }
    public String getTitle() { return title; }
    public String getTargetGrade() { return targetGrade; }
    public int getRequiredAttendance() { return requiredAttendance; }
    public int getRequiredKnowledge() { return requiredKnowledge; }
    public int getRequiredExperience() { return requiredExperience; }
    public int getMaxSubjects() { return maxSubjects; }
    public int getDurationDays() { return durationDays; }
    public boolean isUnlocked() { return unlocked; }
}
