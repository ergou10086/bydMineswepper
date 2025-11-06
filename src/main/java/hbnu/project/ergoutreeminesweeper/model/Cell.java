package hbnu.project.ergoutreeminesweeper.model;

/**
 * 格子数据模型
 * 表示扫雷游戏中的单个格子状态
 */
public class Cell {
    private final int row;
    private final int col;
    private boolean isMine;            // 是否是地雷
    private boolean isRevealed;        // 是否已翻开
    private boolean isFlagged;         // 是否被标记
    private int adjacentMines;         // 周围地雷数量

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
        this.isMine = false;
        this.isRevealed = false;
        this.isFlagged = false;
        this.adjacentMines = 0;
    }

    // Getter和Setter方法
    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isMine() {
        return isMine;
    }

    public void setMine(boolean mine) {
        isMine = mine;
    }

    public boolean isRevealed() {
        return isRevealed;
    }

    public void setRevealed(boolean revealed) {
        isRevealed = revealed;
    }

    public boolean isFlagged() {
        return isFlagged;
    }

    public void setFlagged(boolean flagged) {
        isFlagged = flagged;
    }

    public int getAdjacentMines() {
        return adjacentMines;
    }

    public void setAdjacentMines(int adjacentMines) {
        this.adjacentMines = adjacentMines;
    }
}

