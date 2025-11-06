package hbnu.project.ergoutreeminesweeper.model;

/**
 * 游戏配置类
 * 存储游戏的基础配置参数
 */
public class GameConfig {
    private final int rows;
    private final int cols;
    private final int mineCount;

    public GameConfig(int rows, int cols, int mineCount) {
        this.rows = rows;
        this.cols = cols;
        this.mineCount = mineCount;
    }

    /**
     * 预设难度配置（扩展点）
     */
    public static GameConfig easy() {
        return new GameConfig(9, 9, 10);
    }

    public static GameConfig medium() {
        return new GameConfig(16, 16, 40);
    }

    public static GameConfig hard() {
        return new GameConfig(16, 30, 99);
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getMineCount() {
        return mineCount;
    }

    /**
     * 验证配置的有效性
     */
    public boolean isValid() {
        return rows > 0 && cols > 0 && mineCount > 0 && mineCount < rows * cols;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        GameConfig that = (GameConfig) obj;
        return rows == that.rows && cols == that.cols && mineCount == that.mineCount;
    }

    @Override
    public int hashCode() {
        int result = rows;
        result = 31 * result + cols;
        result = 31 * result + mineCount;
        return result;
    }
}

