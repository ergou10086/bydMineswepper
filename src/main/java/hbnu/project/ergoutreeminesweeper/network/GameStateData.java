package hbnu.project.ergoutreeminesweeper.network;

import java.io.Serializable;

/**
 * 游戏状态数据
 * 用于在联机模式中同步游戏进度
 */
public class GameStateData implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final int revealedCount;
    private final int totalCells;
    private final int elapsedSeconds;
    private final boolean isPlaying;
    
    public GameStateData(int revealedCount, int totalCells, int elapsedSeconds, boolean isPlaying) {
        this.revealedCount = revealedCount;
        this.totalCells = totalCells;
        this.elapsedSeconds = elapsedSeconds;
        this.isPlaying = isPlaying;
    }
    
    public int getRevealedCount() {
        return revealedCount;
    }
    
    public int getTotalCells() {
        return totalCells;
    }
    
    public int getElapsedSeconds() {
        return elapsedSeconds;
    }
    
    public boolean isPlaying() {
        return isPlaying;
    }
    
    public double getProgress() {
        return totalCells > 0 ? (double) revealedCount / totalCells : 0;
    }
}

