package hbnu.project.ergoutreeminesweeper.util;

import javafx.scene.paint.Color;
import org.kordamp.bootstrapfx.BootstrapFX;

/**
 * UI主题工具类
 * 负责管理应用的主题配置和样式常量
 */
public class UIThemeUtil {
    
    // 颜色方案
    public static final Color PRIMARY_COLOR = Color.web("#2c3e50");
    public static final Color SUCCESS_COLOR = Color.web("#27ae60");
    public static final Color DANGER_COLOR = Color.web("#e74c3c");
    public static final Color WARNING_COLOR = Color.web("#f39c12");
    public static final Color INFO_COLOR = Color.web("#3498db");
    
    // 格子颜色
    public static final Color CELL_UNREVEALED = Color.web("#95a5a6");
    public static final Color CELL_REVEALED = Color.web("#ecf0f1");
    public static final Color CELL_MINE = Color.web("#e74c3c");
    public static final Color CELL_FLAG = Color.web("#f1c40f");
    
    // 数字颜色（基于周围地雷数）
    public static final Color[] NUMBER_COLORS = {
        Color.TRANSPARENT,      // 0
        Color.web("#3498db"),   // 1 - 蓝色
        Color.web("#27ae60"),   // 2 - 绿色
        Color.web("#e74c3c"),   // 3 - 红色
        Color.web("#9b59b6"),   // 4 - 紫色
        Color.web("#e67e22"),   // 5 - 橙色
        Color.web("#1abc9c"),   // 6 - 青色
        Color.web("#34495e"),   // 7 - 深灰
        Color.web("#7f8c8d")    // 8 - 灰色
    };
    
    private static boolean isDarkMode = false;
    
    /**
     * 获取BootstrapFX样式表URL
     */
    public static String getBootstrapStylesheet() {
        return BootstrapFX.bootstrapFXStylesheet();
    }
    
    /**
     * 获取自定义CSS样式
     */
    public static String getCustomStyles() {
        return UIThemeUtil.class.getResource("/styles/custom.css") != null 
            ? UIThemeUtil.class.getResource("/styles/custom.css").toExternalForm()
            : null;
    }
    
    /**
     * 获取格子样式CSS（未翻开）
     */
    public static String getCellUnrevealedStyle() {
        return "-fx-background-color: linear-gradient(to bottom, #bdc3c7 0%, #95a5a6 100%);" +
               "-fx-border-color: #7f8c8d;" +
               "-fx-border-width: 1;" +
               "-fx-background-radius: 3;" +
               "-fx-border-radius: 3;" +
               "-fx-cursor: hand;" +
               "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 2, 0, 0, 1);";
    }
    
    /**
     * 获取格子样式CSS（已翻开）
     */
    public static String getCellRevealedStyle() {
        return "-fx-background-color: #ecf0f1;" +
               "-fx-border-color: #bdc3c7;" +
               "-fx-border-width: 1;" +
               "-fx-background-radius: 3;" +
               "-fx-border-radius: 3;";
    }
    
    /**
     * 获取地雷格子样式CSS
     */
    public static String getCellMineStyle() {
        return "-fx-background-color: linear-gradient(to bottom, #e74c3c 0%, #c0392b 100%);" +
               "-fx-border-color: #a93226;" +
               "-fx-border-width: 1;" +
               "-fx-background-radius: 3;" +
               "-fx-border-radius: 3;" +
               "-fx-effect: dropshadow(three-pass-box, rgba(231,76,60,0.4), 4, 0, 0, 0);";
    }
    
    /**
     * 获取标记格子样式CSS
     */
    public static String getCellFlaggedStyle() {
        return "-fx-background-color: linear-gradient(to bottom, #f1c40f 0%, #f39c12 100%);" +
               "-fx-border-color: #e67e22;" +
               "-fx-border-width: 1;" +
               "-fx-background-radius: 3;" +
               "-fx-border-radius: 3;" +
               "-fx-effect: dropshadow(three-pass-box, rgba(241,196,15,0.3), 2, 0, 0, 1);";
    }
    
    /**
     * 获取数字颜色（十六进制格式）
     */
    public static String getNumberColorHex(int number) {
        if (number < 0 || number >= NUMBER_COLORS.length) {
            return "#000000";
        }
        Color color = NUMBER_COLORS[number];
        return String.format("#%02X%02X%02X",
            (int)(color.getRed() * 255),
            (int)(color.getGreen() * 255),
            (int)(color.getBlue() * 255));
    }
    
    /**
     * 切换深色/浅色模式（扩展点）
     */
    public static void toggleDarkMode() {
        isDarkMode = !isDarkMode;
    }
    
    public static boolean isDarkMode() {
        return isDarkMode;
    }
}

