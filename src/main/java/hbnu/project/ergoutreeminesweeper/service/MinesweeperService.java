package hbnu.project.ergoutreeminesweeper.service;

import hbnu.project.ergoutreeminesweeper.model.GameBoard;
import hbnu.project.ergoutreeminesweeper.model.GameConfig;

/**
 * 扫雷游戏服务接口
 * 定义核心游戏逻辑的抽象方法
 */
public interface MinesweeperService {
    /**
     * 初始化游戏
     */
    GameBoard initializeGame(GameConfig config);

    /**
     * 生成地雷（首次点击后生成，确保首次点击不是地雷）
     */
    void generateMines(GameBoard board, int excludeRow, int excludeCol);

    /**
     * 翻开格子
     * @param revealedCells 用于记录所有被翻开的格子（可选）
     * @return 是否成功翻开（踩到地雷返回false）
     */
    boolean revealCell(GameBoard board, int row, int col, java.util.List<int[]> revealedCells);

    /**
     * 切换标记状态
     */
    void toggleFlag(GameBoard board, int row, int col);

    /**
     * 检查游戏是否胜利
     */
    boolean checkWin(GameBoard board);

    /**
     * 重置游戏
     */
    void resetGame(GameBoard board);

    /**
     * 快速扫雷：同时按下左右键时，若已标记的旗子数量等于当前数字，自动翻开周围未标记的方块
     * @return 翻开的格子列表
     */
    java.util.List<int[]> quickReveal(GameBoard board, int row, int col);
}

