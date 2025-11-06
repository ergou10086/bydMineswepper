package hbnu.project.ergoutreeminesweeper.view;

import hbnu.project.ergoutreeminesweeper.model.Cell;
import hbnu.project.ergoutreeminesweeper.util.IconLoader;
import hbnu.project.ergoutreeminesweeper.util.UIThemeUtil;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.input.MouseButton;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * 格子视图组件 - 美化版
 * 负责单个格子的UI渲染和交互，使用现代化样式和动画效果
 */
public class CellView extends Button {
    private static final int CELL_SIZE = 35; // 增大格子尺寸以适应更好的视觉效果
    private final Cell cell;
    private final CellClickHandler clickHandler;

    public CellView(Cell cell, CellClickHandler clickHandler) {
        this.cell = cell;
        this.clickHandler = clickHandler;
        initializeView();
        setupEventHandlers();
    }

    /**
     * 初始化格子外观（使用现代化样式）
     */
    private void initializeView() {
        setPrefSize(CELL_SIZE, CELL_SIZE);
        setMinSize(CELL_SIZE, CELL_SIZE);
        setMaxSize(CELL_SIZE, CELL_SIZE);
        setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        setAlignment(Pos.CENTER);
        setFocusTraversable(false); // 去除焦点边框
        updateDisplay();
    }

    /**
     * 设置鼠标事件处理（添加交互动画）
     */
    private void setupEventHandlers() {
        // 跟踪按下的鼠标按钮
        final boolean[] leftPressed = {false};
        final boolean[] rightPressed = {false};
        
        // 鼠标按下事件
        setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                leftPressed[0] = true;
            } else if (event.getButton() == MouseButton.SECONDARY) {
                rightPressed[0] = true;
            }
            
            // 如果同时按下左右键，触发快速扫雷
            if (leftPressed[0] && rightPressed[0]) {
                clickHandler.onQuickReveal(cell.getRow(), cell.getCol());
                event.consume();
            }
        });
        
        // 鼠标释放事件
        setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                leftPressed[0] = false;
            } else if (event.getButton() == MouseButton.SECONDARY) {
                rightPressed[0] = false;
            }
        });
        
        // 鼠标点击事件
        setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && !rightPressed[0]) {
                clickHandler.onLeftClick(cell.getRow(), cell.getCol());
            } else if (event.getButton() == MouseButton.SECONDARY && !leftPressed[0]) {
                clickHandler.onRightClick(cell.getRow(), cell.getCol());
                // 标记动画
                playScaleAnimation();
            }
            event.consume();
        });
        
        // 鼠标悬停效果（仅未翻开的格子）
        setOnMouseEntered(event -> {
            if (!cell.isRevealed() && !isDisabled()) {
                setStyle(getStyle() + "-fx-opacity: 0.8;");
            }
        });
        
        setOnMouseExited(event -> {
            if (!cell.isRevealed() && !isDisabled()) {
                setStyle(getStyle().replace("-fx-opacity: 0.8;", ""));
            }
        });
    }
    
    /**
     * 播放缩放动画
     */
    private void playScaleAnimation() {
        ScaleTransition scale = new ScaleTransition(Duration.millis(100), this);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(0.9);
        scale.setToY(0.9);
        scale.setAutoReverse(true);
        scale.setCycleCount(2);
        scale.play();
    }

    /**
     * 更新格子显示（使用UIThemeUtil美化样式）
     */
    public void updateDisplay() {
        // 清空图形和文本
        setGraphic(null);
        setText("");
        
        if (cell.isRevealed()) {
            setDisable(true);
            if (cell.isMine()) {
                // 使用自定义地雷图标和主题样式
                setGraphic(IconLoader.createMineIcon(CELL_SIZE * 0.65));
                setStyle(UIThemeUtil.getCellMineStyle());
            } else {
                int adjacentMines = cell.getAdjacentMines();
                if (adjacentMines > 0) {
                    setText(String.valueOf(adjacentMines));
                    // 使用主题颜色
                    setStyle(UIThemeUtil.getCellRevealedStyle() + 
                            "-fx-text-fill: " + UIThemeUtil.getNumberColorHex(adjacentMines) + ";");
                } else {
                    setText("");
                    setStyle(UIThemeUtil.getCellRevealedStyle());
                }
            }
        } else if (cell.isFlagged()) {
            // 使用自定义旗帜图标和主题样式
            setGraphic(IconLoader.createFlagIcon(CELL_SIZE * 0.65));
            setStyle(UIThemeUtil.getCellFlaggedStyle());
        } else {
            // 未翻开状态
            setStyle(UIThemeUtil.getCellUnrevealedStyle());
        }
    }

    /**
     * 格子点击事件处理器接口
     */
    public interface CellClickHandler {
        void onLeftClick(int row, int col);
        void onRightClick(int row, int col);
        void onQuickReveal(int row, int col);
    }
}

