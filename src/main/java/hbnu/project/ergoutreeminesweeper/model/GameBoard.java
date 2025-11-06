package hbnu.project.ergoutreeminesweeper.model;

/**
 * 游戏面板数据模型
 * 存储整个游戏的状态信息
 */
public class GameBoard {
    private final GameConfig config;
    private final Cell[][] cells;
    private GameState gameState;
    private int revealedCount;      // 已翻开的格子数
    private int flaggedCount;       // 已标记的格子数

    public GameBoard(GameConfig config) {
        this.config = config;
        this.cells = new Cell[config.getRows()][config.getCols()];
        this.gameState = GameState.READY;
        this.revealedCount = 0;
        this.flaggedCount = 0;
        initializeCells();
    }

    /**
     * 初始化所有格子
     */
    private void initializeCells() {
        for (int i = 0; i < config.getRows(); i++) {
            for (int j = 0; j < config.getCols(); j++) {
                cells[i][j] = new Cell(i, j);
            }
        }
    }

    public Cell getCell(int row, int col) {
        if (isValidPosition(row, col)) {
            return cells[row][col];
        }
        return null;
    }

    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < config.getRows() && col >= 0 && col < config.getCols();
    }

    public GameConfig getConfig() {
        return config;
    }

    public Cell[][] getCells() {
        return cells;
    }

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    public int getRevealedCount() {
        return revealedCount;
    }

    public void incrementRevealedCount() {
        this.revealedCount++;
    }

    public int getFlaggedCount() {
        return flaggedCount;
    }

    public void incrementFlaggedCount() {
        this.flaggedCount++;
    }

    public void decrementFlaggedCount() {
        this.flaggedCount--;
    }

    public int getRemainingMines() {
        return config.getMineCount() - flaggedCount;
    }

    /**
     * 游戏状态枚举
     */
    public enum GameState {
        READY,      // 准备中
        PLAYING,    // 游戏中
        WON,        // 胜利
        LOST        // 失败
    }
}

