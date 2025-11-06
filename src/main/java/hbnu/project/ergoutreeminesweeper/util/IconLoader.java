package hbnu.project.ergoutreeminesweeper.util;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * 图标加载工具类
 * 负责加载和创建游戏中使用的图标
 */
public class IconLoader {
    
    /**
     * 创建地雷图标（使用SVG路径简化版）
     */
    public static Node createMineIcon(double size) {
        SVGPath mine = new SVGPath();
        // 简化的地雷图标SVG路径
        mine.setContent("M 20 10 A 10 10 0 1 1 0 10 A 10 10 0 1 1 20 10 M 10 2 L 10 18 M 2 10 L 18 10 M 4 4 L 16 16 M 16 4 L 4 16");
        mine.setFill(Color.BLACK);
        mine.setStroke(Color.BLACK);
        mine.setStrokeWidth(1.5);
        
        StackPane pane = new StackPane(mine);
        pane.setPrefSize(size, size);
        pane.setMaxSize(size, size);
        pane.setMinSize(size, size);
        
        // 缩放到合适大小
        double scale = size / 20.0;
        mine.setScaleX(scale);
        mine.setScaleY(scale);
        
        return pane;
    }
    
    /**
     * 创建旗帜图标（使用SVG路径简化版）
     */
    public static Node createFlagIcon(double size) {
        SVGPath flag = new SVGPath();
        // 简化的旗帜图标SVG路径
        flag.setContent("M 5 2 L 5 18 M 5 2 L 15 5 L 5 8 Z");
        flag.setFill(Color.RED);
        flag.setStroke(Color.DARKRED);
        flag.setStrokeWidth(1);
        
        StackPane pane = new StackPane(flag);
        pane.setPrefSize(size, size);
        pane.setMaxSize(size, size);
        pane.setMinSize(size, size);
        
        // 缩放到合适大小
        double scale = size / 20.0;
        flag.setScaleX(scale);
        flag.setScaleY(scale);
        
        return pane;
    }
    
    /**
     * 尝试从资源加载SVG图标
     * 由于JavaFX不直接支持完整SVG，这里提供一个扩展点
     */
    public static ImageView loadSvgAsImage(String resourcePath, double width, double height) {
        try {
            // 如果将来需要支持完整SVG，可以在这里添加转换逻辑
            // 目前返回空的ImageView
            Image image = new Image(IconLoader.class.getResourceAsStream(resourcePath));
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(width);
            imageView.setFitHeight(height);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (Exception e) {
            // 如果加载失败，返回null
            return null;
        }
    }
}

