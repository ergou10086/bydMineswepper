package hbnu.project.ergoutreeminesweeper.controller;

import hbnu.project.ergoutreeminesweeper.model.GameBoard;
import hbnu.project.ergoutreeminesweeper.model.GameConfig;
import hbnu.project.ergoutreeminesweeper.observer.GameStateObserver;
import hbnu.project.ergoutreeminesweeper.service.LeaderboardService;
import hbnu.project.ergoutreeminesweeper.service.MinesweeperService;

import java.util.ArrayList;
import java.util.List;

/**
 * 游戏控制器
 * 连接View和Service，处理用户交互事件
 */
public class GameController {
    private final MinesweeperService service;
    private final LeaderboardService leaderboardService;
    private GameBoard gameBoard;
    private boolean isFirstClick;
    private final List<GameStateObserver> observers;

    public GameController(MinesweeperService service) {
        this.service = service;
        this.leaderboardService = new LeaderboardService();
        this.observers = new ArrayList<>();
        this.isFirstClick = true;
    }

    /**
     * 添加观察者
     */
    public void addObserver(GameStateObserver observer) {
        observers.add(observer);
    }

    /**
     * 移除观察者
     */
    public void removeObserver(GameStateObserver observer) {
        observers.remove(observer);
    }

    /**
     * 启动新游戏
     */
    public void startNewGame(GameConfig config) {
        this.gameBoard = service.initializeGame(config);
        this.isFirstClick = true;
        notifyGameReset();
    }

    /**
     * 处理左键点击格子
     */
    public void handleCellClick(int row, int col) {
        if (gameBoard == null || !isGamePlayable()) {
            return;
        }

        // 首次点击时生成地雷
        if (isFirstClick) {
            service.generateMines(gameBoard, row, col);
            gameBoard.setGameState(GameBoard.GameState.PLAYING);
            isFirstClick = false;
            // 通知视图游戏状态已改变，触发计时器启动
            notifyGameStateChanged(GameBoard.GameState.PLAYING);
        }

        // 翻开格子
        boolean success = service.revealCell(gameBoard, row, col, null);

        // 通知视图更新
        notifyCellUpdated(row, col);

        if (!success) {
            // 踩到地雷，游戏失败
            notifyGameStateChanged(GameBoard.GameState.LOST);
        } else if (service.checkWin(gameBoard)) {
            // 游戏胜利
            notifyGameStateChanged(GameBoard.GameState.WON);
        }
    }

    /**
     * 处理右键标记格子
     */
    public void handleCellFlag(int row, int col) {
        if (gameBoard == null || !isGamePlayable()) {
            return;
        }

        service.toggleFlag(gameBoard, row, col);
        notifyCellUpdated(row, col);
        notifyRemainingMinesChanged(gameBoard.getRemainingMines());
    }

    /**
     * 处理快速扫雷（左右键同时按下）
     */
    public void handleQuickReveal(int row, int col) {
        if (gameBoard == null || !isGamePlayable() || isFirstClick) {
            return;
        }

        List<int[]> revealedCells = service.quickReveal(gameBoard, row, col);
        
        if (!revealedCells.isEmpty()) {
            // 通知视图更新
            notifyCellUpdated(row, col);
            
            // 检查游戏状态
            if (gameBoard.getGameState() == GameBoard.GameState.LOST) {
                notifyGameStateChanged(GameBoard.GameState.LOST);
            } else if (service.checkWin(gameBoard)) {
                notifyGameStateChanged(GameBoard.GameState.WON);
            }
        }
    }

    /**
     * 重新开始游戏
     */
    public void restartGame() {
        if (gameBoard != null) {
            service.resetGame(gameBoard);
            this.isFirstClick = true;
            notifyGameReset();
        }
    }

    /**
     * 获取排行榜服务
     */
    public LeaderboardService getLeaderboardService() {
        return leaderboardService;
    }

    /**
     * 游戏是否可继续进行
     */
    private boolean isGamePlayable() {
        GameBoard.GameState state = gameBoard.getGameState();
        return state == GameBoard.GameState.READY || state == GameBoard.GameState.PLAYING;
    }

    /**
     * 获取游戏面板（供视图访问）
     */
    public GameBoard getGameBoard() {
        return gameBoard;
    }

    // ========== 观察者通知方法 ==========

    private void notifyCellUpdated(int row, int col) {
        for (GameStateObserver observer : observers) {
            observer.onCellUpdated(row, col);
        }
    }

    private void notifyGameStateChanged(GameBoard.GameState newState) {
        for (GameStateObserver observer : observers) {
            observer.onGameStateChanged(newState);
        }
    }

    private void notifyRemainingMinesChanged(int remaining) {
        for (GameStateObserver observer : observers) {
            observer.onRemainingMinesChanged(remaining);
        }
    }

    private void notifyGameReset() {
        for (GameStateObserver observer : observers) {
            observer.onGameReset();
        }
    }
}

