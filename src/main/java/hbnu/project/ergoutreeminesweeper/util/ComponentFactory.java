package hbnu.project.ergoutreeminesweeper.util;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.controlsfx.control.Notifications;
import org.controlsfx.glyphfont.GlyphFont;
import org.controlsfx.glyphfont.GlyphFontRegistry;

/**
 * 组件工厂类
 * 负责创建和配置统一样式的UI组件
 */
public class ComponentFactory {
    
    private static GlyphFont fontAwesome;
    
    static {
        try {
            // 尝试注册FontAwesome（如果可用）
            fontAwesome = GlyphFontRegistry.font("FontAwesome");
        } catch (Exception e) {
            fontAwesome = null;
        }
    }
    
    /**
     * 创建标题标签
     */
    public static Label createTitleLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 24));
        label.setStyle("-fx-text-fill: #2c3e50;");
        return label;
    }
    
    /**
     * 创建信息标签
     */
    public static Label createInfoLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.NORMAL, 14));
        label.setStyle("-fx-text-fill: #34495e; -fx-padding: 5;");
        return label;
    }
    
    /**
     * 创建状态标签（带样式）
     */
    public static Label createStatusLabel(String text, String styleClass) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 14));
        label.getStyleClass().addAll("label", styleClass);
        label.setStyle("-fx-padding: 5 10; -fx-background-radius: 5; -fx-text-fill: white;");
        return label;
    }
    
    /**
     * 创建主按钮（Bootstrap样式）
     */
    public static Button createPrimaryButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().addAll("btn", "btn-primary");
        button.setFont(Font.font("System", FontWeight.NORMAL, 13));
        button.setMinWidth(100);
        return button;
    }
    
    /**
     * 创建成功按钮
     */
    public static Button createSuccessButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().addAll("btn", "btn-success");
        button.setFont(Font.font("System", FontWeight.NORMAL, 13));
        button.setMinWidth(100);
        return button;
    }
    
    /**
     * 创建警告按钮
     */
    public static Button createWarningButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().addAll("btn", "btn-warning");
        button.setFont(Font.font("System", FontWeight.NORMAL, 13));
        button.setMinWidth(100);
        return button;
    }
    
    /**
     * 创建样式化的下拉框
     */
    public static <T> ComboBox<T> createStyledComboBox() {
        ComboBox<T> comboBox = new ComboBox<>();
        comboBox.setStyle("-fx-font-size: 13px; -fx-background-radius: 5; -fx-border-radius: 5;");
        comboBox.setMinWidth(150);
        return comboBox;
    }
    
    /**
     * 创建信息面板容器
     */
    public static HBox createInfoPanel() {
        HBox panel = new HBox(15);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");
        return panel;
    }
    
    /**
     * 创建控制面板容器
     */
    public static HBox createControlPanel() {
        HBox panel = new HBox(10);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(10));
        return panel;
    }
    
    /**
     * 创建垂直容器
     */
    public static VBox createVBox(double spacing) {
        VBox vbox = new VBox(spacing);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(15));
        return vbox;
    }
    
    /**
     * 创建弹性空间
     */
    public static Region createSpacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        VBox.setVgrow(spacer, Priority.ALWAYS);
        return spacer;
    }
    
    /**
     * 显示通知（使用ControlsFX）
     */
    public static void showNotification(String title, String message) {
        Notifications.create()
            .title(title)
            .text(message)
            .darkStyle()
            .position(Pos.TOP_RIGHT)
            .showInformation();
    }
    
    /**
     * 创建带图标的标签（如果FontAwesome可用）
     */
    public static Label createIconLabel(String text, String iconCode) {
        Label label = new Label(text);
        if (fontAwesome != null) {
            try {
                label.setGraphic(fontAwesome.create(iconCode).size(16));
            } catch (Exception e) {
                // 如果图标加载失败，只显示文本
            }
        }
        label.setFont(Font.font("System", FontWeight.NORMAL, 14));
        return label;
    }
    
    /**
     * 创建分隔符
     */
    public static Separator createSeparator() {
        Separator separator = new Separator();
        separator.setPadding(new Insets(5, 0, 5, 0));
        return separator;
    }
}

