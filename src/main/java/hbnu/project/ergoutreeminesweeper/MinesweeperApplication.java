package hbnu.project.ergoutreeminesweeper;

import hbnu.project.ergoutreeminesweeper.controller.GameController;
import hbnu.project.ergoutreeminesweeper.model.GameConfig;
import hbnu.project.ergoutreeminesweeper.service.MinesweeperService;
import hbnu.project.ergoutreeminesweeper.service.MinesweeperServiceImpl;
import hbnu.project.ergoutreeminesweeper.view.GameView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX扫雷游戏主应用类
 * 程序入口，负责组装各层组件并启动应用
 */
public class MinesweeperApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 组装各层组件
        MinesweeperService service = new MinesweeperServiceImpl();
        GameController controller = new GameController(service);
        GameView gameView = new GameView(controller);

        // 将窗口引用传递给视图（用于自动调整大小）
        gameView.setStage(primaryStage);

        // 创建场景并显示
        Scene scene = gameView.createScene();
        
        // 窗口配置
        primaryStage.setTitle("ErgouTreeJavaFX 扫雷游戏");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        
        // 设置窗口图标（如果有的话）
        // primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/icon.png")));
        
        // 启动默认难度游戏
        controller.startNewGame(GameConfig.easy());
        
        // 显示窗口
        primaryStage.show();
        
        // 窗口居中显示
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

