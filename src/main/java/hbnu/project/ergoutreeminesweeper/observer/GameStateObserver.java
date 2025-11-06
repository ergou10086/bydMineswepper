package hbnu.project.ergoutreeminesweeper.observer;

import hbnu.project.ergoutreeminesweeper.model.GameBoard;

/**
 * 游戏状态观察者接口
 * 用于实现Model和View的解耦
 */
public interface GameStateObserver {
    /**
     * 当格子状态更新时调用
     */
    void onCellUpdated(int row, int col);

    /**
     * 当游戏状态改变时调用
     */
    void onGameStateChanged(GameBoard.GameState newState);

    /**
     * 当剩余地雷数改变时调用
     */
    void onRemainingMinesChanged(int remaining);

    /**
     * 当游戏重置时调用
     */
    void onGameReset();
}

