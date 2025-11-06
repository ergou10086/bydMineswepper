package hbnu.project.ergoutreeminesweeper.service;

import hbnu.project.ergoutreeminesweeper.model.Cell;
import hbnu.project.ergoutreeminesweeper.model.GameBoard;
import hbnu.project.ergoutreeminesweeper.model.GameConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 扫雷游戏服务实现类
 * 实现所有核心游戏逻辑
 */
public class MinesweeperServiceImpl implements MinesweeperService {
    // 八个方向的偏移量（用于查找相邻格子）
    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    @Override
    public GameBoard initializeGame(GameConfig config) {
        if (!config.isValid()) {
            throw new IllegalArgumentException("无效的游戏配置");
        }
        return new GameBoard(config);
    }

    @Override
    public void generateMines(GameBoard board, int excludeRow, int excludeCol) {
        GameConfig config = board.getConfig();
        int totalCells = config.getRows() * config.getCols();

        // 创建所有可能的位置列表
        List<Integer> positions = new ArrayList<>();
        for (int i = 0; i < totalCells; i++) {
            int row = i / config.getCols();
            int col = i % config.getCols();
            // 排除首次点击的位置
            if (row != excludeRow || col != excludeCol) {
                positions.add(i);
            }
        }

        // 随机打乱并选择前N个位置放置地雷
        Collections.shuffle(positions);
        for (int i = 0; i < config.getMineCount(); i++) {
            int pos = positions.get(i);
            int row = pos / config.getCols();
            int col = pos % config.getCols();
            board.getCell(row, col).setMine(true);
        }

        // 计算每个格子周围的地雷数量
        calculateAdjacentMines(board);
    }

    /**
     * 计算所有格子周围的地雷数量
     */
    private void calculateAdjacentMines(GameBoard board) {
        GameConfig config = board.getConfig();
        for (int row = 0; row < config.getRows(); row++) {
            for (int col = 0; col < config.getCols(); col++) {
                Cell cell = board.getCell(row, col);
                if (!cell.isMine()) {
                    int count = countAdjacentMines(board, row, col);
                    cell.setAdjacentMines(count);
                }
            }
        }
    }

    /**
     * 计算指定格子周围的地雷数量
     */
    private int countAdjacentMines(GameBoard board, int row, int col) {
        int count = 0;
        for (int[] dir : DIRECTIONS) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            if (board.isValidPosition(newRow, newCol)) {
                if (board.getCell(newRow, newCol).isMine()) {
                    count++;
                }
            }
        }
        return count;
    }

    @Override
    public boolean revealCell(GameBoard board, int row, int col, List<int[]> revealedCells) {
        Cell cell = board.getCell(row, col);
        if (cell == null || cell.isRevealed() || cell.isFlagged()) {
            return true; // 已翻开或已标记的格子不处理
        }

        // 翻开格子
        cell.setRevealed(true);
        board.incrementRevealedCount();
        
        // 记录翻开的格子
        if (revealedCells != null) {
            revealedCells.add(new int[]{row, col});
        }

        // 如果是地雷，游戏失败
        if (cell.isMine()) {
            board.setGameState(GameBoard.GameState.LOST);
            revealAllMines(board);
            return false;
        }

        // 如果周围没有地雷，递归翻开周围的格子
        if (cell.getAdjacentMines() == 0) {
            revealAdjacentCells(board, row, col, revealedCells);
        }

        return true;
    }

    /**
     * 递归翻开周围的空格子
     */
    private void revealAdjacentCells(GameBoard board, int row, int col, List<int[]> revealedCells) {
        for (int[] dir : DIRECTIONS) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            if (board.isValidPosition(newRow, newCol)) {
                Cell adjacentCell = board.getCell(newRow, newCol);
                if (!adjacentCell.isRevealed() && !adjacentCell.isFlagged()) {
                    revealCell(board, newRow, newCol, revealedCells);
                }
            }
        }
    }

    /**
     * 游戏失败时翻开所有地雷
     */
    private void revealAllMines(GameBoard board) {
        GameConfig config = board.getConfig();
        for (int row = 0; row < config.getRows(); row++) {
            for (int col = 0; col < config.getCols(); col++) {
                Cell cell = board.getCell(row, col);
                if (cell.isMine()) {
                    cell.setRevealed(true);
                }
            }
        }
    }

    @Override
    public void toggleFlag(GameBoard board, int row, int col) {
        Cell cell = board.getCell(row, col);
        if (cell == null || cell.isRevealed()) {
            return; // 已翻开的格子不能标记
        }

        if (cell.isFlagged()) {
            cell.setFlagged(false);
            board.decrementFlaggedCount();
        } else {
            cell.setFlagged(true);
            board.incrementFlaggedCount();
        }
    }

    @Override
    public boolean checkWin(GameBoard board) {
        GameConfig config = board.getConfig();
        int totalCells = config.getRows() * config.getCols();
        int nonMineCells = totalCells - config.getMineCount();

        // 如果所有非地雷格子都被翻开，则游戏胜利
        if (board.getRevealedCount() == nonMineCells) {
            board.setGameState(GameBoard.GameState.WON);
            return true;
        }
        return false;
    }

    @Override
    public void resetGame(GameBoard board) {
        GameConfig config = board.getConfig();
        // 重置所有格子状态
        for (int row = 0; row < config.getRows(); row++) {
            for (int col = 0; col < config.getCols(); col++) {
                Cell cell = board.getCell(row, col);
                cell.setMine(false);
                cell.setRevealed(false);
                cell.setFlagged(false);
                cell.setAdjacentMines(0);
            }
        }
        board.setGameState(GameBoard.GameState.READY);
    }

    @Override
    public List<int[]> quickReveal(GameBoard board, int row, int col) {
        List<int[]> revealedCells = new ArrayList<>();
        Cell cell = board.getCell(row, col);
        
        // 只有已翻开的格子才能进行快速扫雷
        if (cell == null || !cell.isRevealed() || cell.getAdjacentMines() == 0) {
            return revealedCells;
        }
        
        // 计算周围已标记的旗子数量
        int flaggedCount = 0;
        for (int[] dir : DIRECTIONS) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            if (board.isValidPosition(newRow, newCol)) {
                Cell adjacentCell = board.getCell(newRow, newCol);
                if (adjacentCell.isFlagged()) {
                    flaggedCount++;
                }
            }
        }
        
        // 只有当标记数量等于周围地雷数量时才能快速扫雷
        if (flaggedCount != cell.getAdjacentMines()) {
            return revealedCells;
        }
        
        // 翻开周围未标记的格子
        for (int[] dir : DIRECTIONS) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            if (board.isValidPosition(newRow, newCol)) {
                Cell adjacentCell = board.getCell(newRow, newCol);
                if (!adjacentCell.isRevealed() && !adjacentCell.isFlagged()) {
                    if (revealCellForQuick(board, newRow, newCol, revealedCells)) {
                        revealedCells.add(new int[]{newRow, newCol});
                    }
                }
            }
        }
        
        return revealedCells;
    }

    /**
     * 快速扫雷时翻开格子（记录所有翻开的格子）
     */
    private boolean revealCellForQuick(GameBoard board, int row, int col, List<int[]> revealedCells) {
        Cell cell = board.getCell(row, col);
        if (cell == null || cell.isRevealed() || cell.isFlagged()) {
            return false;
        }

        // 翻开格子
        cell.setRevealed(true);
        board.incrementRevealedCount();

        // 如果是地雷，游戏失败
        if (cell.isMine()) {
            board.setGameState(GameBoard.GameState.LOST);
            revealAllMines(board);
            return false;
        }

        // 如果周围没有地雷，递归翻开周围的格子
        if (cell.getAdjacentMines() == 0) {
            for (int[] dir : DIRECTIONS) {
                int newRow = row + dir[0];
                int newCol = col + dir[1];
                if (board.isValidPosition(newRow, newCol)) {
                    Cell adjacentCell = board.getCell(newRow, newCol);
                    if (!adjacentCell.isRevealed() && !adjacentCell.isFlagged()) {
                        if (revealCellForQuick(board, newRow, newCol, revealedCells)) {
                            revealedCells.add(new int[]{newRow, newCol});
                        }
                    }
                }
            }
        }

        return true;
    }
}

