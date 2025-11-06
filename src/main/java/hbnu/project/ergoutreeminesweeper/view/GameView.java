package hbnu.project.ergoutreeminesweeper.view;

import hbnu.project.ergoutreeminesweeper.controller.GameController;
import hbnu.project.ergoutreeminesweeper.model.Cell;
import hbnu.project.ergoutreeminesweeper.model.GameBoard;
import hbnu.project.ergoutreeminesweeper.model.GameConfig;
import hbnu.project.ergoutreeminesweeper.observer.GameStateObserver;
import hbnu.project.ergoutreeminesweeper.util.ComponentFactory;
import hbnu.project.ergoutreeminesweeper.service.LeaderboardService;
import hbnu.project.ergoutreeminesweeper.util.UIThemeUtil;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;

/**
 * 游戏主视图 - 美化版
 * 使用BootstrapFX、ControlsFX等库打造现代化UI
 */
public class GameView implements GameStateObserver {
    private final GameController controller;
    private BorderPane root;
    private GridPane gameGrid;
    private CellView[][] cellViews;
    private Label mineCountLabel;
    private Label gameStatusLabel;
    private Label timerLabel;
    private ComboBox<String> difficultyComboBox;
    private javafx.stage.Stage stage;
    private ProgressBar progressBar;
    private Timeline gameTimer;
    private int elapsedSeconds;

    public GameView(GameController controller) {
        this.controller = controller;
        this.controller.addObserver(this);
        initializeTimer();
    }

    /**
     * 初始化计时器
     */
    private void initializeTimer() {
        elapsedSeconds = 0;
        gameTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            elapsedSeconds++;
            updateTimerDisplay();
        }));
        gameTimer.setCycleCount(Animation.INDEFINITE);
    }

    /**
     * 更新计时器显示
     */
    private void updateTimerDisplay() {
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    /**
     * 启动计时器
     */
    private void startTimer() {
        elapsedSeconds = 0;
        updateTimerDisplay();
        gameTimer.play();
    }

    /**
     * 停止计时器
     */
    private void stopTimer() {
        gameTimer.stop();
    }

    /**
     * 重置计时器
     */
    private void resetTimer() {
        gameTimer.stop();
        elapsedSeconds = 0;
        updateTimerDisplay();
    }

    /**
     * 设置窗口引用（用于自动调整窗口大小）
     */
    public void setStage(javafx.stage.Stage stage) {
        this.stage = stage;
    }

    /**
     * 创建场景
     */
    public Scene createScene() {
        root = new BorderPane();
        root.setPadding(new Insets(0));
        
        // 应用简洁的纯色背景
        root.setStyle("-fx-background-color: #f5f5f5;");

        // 顶部：标题栏和信息面板
        root.setTop(createTopPanel());

        // 中部：游戏网格（稍后初始化）
        VBox centerContainer = new VBox();
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.setPadding(new Insets(20));
        
        Label waitingLabel = ComponentFactory.createInfoLabel("请选择难度开始游戏");
        waitingLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");
        centerContainer.getChildren().add(waitingLabel);
        
        root.setCenter(centerContainer);

        // 底部：控制面板
        root.setBottom(createBottomPanel());

        Scene scene = new Scene(root);
        
        // 应用BootstrapFX样式
        scene.getStylesheets().add(UIThemeUtil.getBootstrapStylesheet());
        
        // 添加自定义样式（如果存在）
        String customStyle = UIThemeUtil.getCustomStyles();
        if (customStyle != null) {
            scene.getStylesheets().add(customStyle);
        }
        
        return scene;
    }

    /**
     * 创建顶部面板（标题栏 + 信息面板）
     */
    private VBox createTopPanel() {
        VBox topPanel = new VBox(15);
        topPanel.setPadding(new Insets(20, 20, 10, 20));
        topPanel.setStyle("-fx-background-color: white; " +
                         "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);");

        // 标题栏
        HBox titleBar = new HBox(10);
        titleBar.setAlignment(Pos.CENTER);
        
        Label titleLabel = ComponentFactory.createTitleLabel("💣 JavaFX 扫雷游戏");
        titleLabel.setStyle("-fx-text-fill: #2c3e50; " +
                           "-fx-font-size: 28px;");
        
        titleBar.getChildren().add(titleLabel);

        // 信息面板（剩余地雷 + 状态 + 计时器）
        HBox infoPanel = ComponentFactory.createInfoPanel();
        infoPanel.setStyle("-fx-background-color: #3498db; " +
                          "-fx-background-radius: 10; " +
                          "-fx-padding: 15;");
        
        // 剩余地雷显示
        VBox mineBox = createInfoBox("💣", "剩余地雷");
        mineCountLabel = new Label("0");
        mineCountLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        mineCountLabel.setStyle("-fx-text-fill: white;");
        mineBox.getChildren().add(mineCountLabel);
        
        // 游戏状态显示
        VBox statusBox = createInfoBox("🎮", "游戏状态");
        gameStatusLabel = new Label("准备开始");
        gameStatusLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        gameStatusLabel.setStyle("-fx-text-fill: white;");
        statusBox.getChildren().add(gameStatusLabel);
        
        // 计时器显示（扩展功能）
        VBox timerBox = createInfoBox("⏱", "时间");
        timerLabel = new Label("00:00");
        timerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        timerLabel.setStyle("-fx-text-fill: white;");
        timerBox.getChildren().add(timerLabel);
        
        infoPanel.getChildren().addAll(mineBox, createVerticalSeparator(), 
                                       statusBox, createVerticalSeparator(), 
                                       timerBox);

        topPanel.getChildren().addAll(titleBar, infoPanel);
        return topPanel;
    }

    /**
     * 创建信息显示盒子
     */
    private VBox createInfoBox(String icon, String title) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Segoe UI", 24));
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        titleLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.8);");
        
        box.getChildren().addAll(iconLabel, titleLabel);
        return box;
    }

    /**
     * 创建垂直分隔线
     */
    private Region createVerticalSeparator() {
        Region separator = new Region();
        separator.setPrefWidth(2);
        separator.setStyle("-fx-background-color: rgba(255,255,255,0.3);");
        return separator;
    }

    /**
     * 创建底部控制面板
     */
    private VBox createBottomPanel() {
        VBox bottomPanel = new VBox(10);
        bottomPanel.setPadding(new Insets(15, 20, 20, 20));
        bottomPanel.setStyle("-fx-background-color: white; " +
                            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, -2);");

        // 控制按钮行
        HBox controlBox = ComponentFactory.createControlPanel();
        controlBox.setAlignment(Pos.CENTER);
        controlBox.setSpacing(15);

        // 难度选择
        Label difficultyLabel = new Label("难度等级:");
        difficultyLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        difficultyLabel.setStyle("-fx-text-fill: #2c3e50;");
        
        difficultyComboBox = ComponentFactory.createStyledComboBox();
        difficultyComboBox.getItems().addAll(
            "🟢 初级 (9×9, 10雷)", 
            "🟡 中级 (16×16, 40雷)", 
            "🔴 高级 (16×30, 99雷)",
            "⚙️ 自定义"
        );
        difficultyComboBox.setValue("🟢 初级 (9×9, 10雷)");
        difficultyComboBox.setOnAction(e -> handleDifficultyChange());
        difficultyComboBox.getStyleClass().add("btn");

        // 重新开始按钮
        Button restartButton = ComponentFactory.createSuccessButton("🔄 重新开始");
        restartButton.setOnAction(e -> {
            controller.restartGame();
            playButtonAnimation(restartButton);
        });

        // 联机模式按钮
        Button onlineButton = ComponentFactory.createSuccessButton("🌐 联机模式");
        onlineButton.setOnAction(e -> showOnlineMode());

        // 排行榜按钮
        Button leaderboardButton = ComponentFactory.createPrimaryButton("🏆 排行榜");
        leaderboardButton.setOnAction(e -> showLeaderboard());

        // 帮助按钮
        Button helpButton = ComponentFactory.createPrimaryButton("❓ 帮助");
        helpButton.setOnAction(e -> showHelpDialog());

        controlBox.getChildren().addAll(
            difficultyLabel, 
            difficultyComboBox,
            restartButton,
            onlineButton,
            leaderboardButton,
            helpButton
        );

        // 进度条（扩展功能：显示翻开进度）
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(400);
        progressBar.setStyle("-fx-accent: #2ecc71;");

        bottomPanel.getChildren().addAll(controlBox, progressBar);
        return bottomPanel;
    }

    /**
     * 按钮动画效果
     */
    private void playButtonAnimation(Button button) {
        FadeTransition fade = new FadeTransition(Duration.millis(150), button);
        fade.setFromValue(1.0);
        fade.setToValue(0.5);
        fade.setAutoReverse(true);
        fade.setCycleCount(2);
        fade.play();
    }

    /**
     * 处理难度改变事件
     */
    private void handleDifficultyChange() {
        int index = difficultyComboBox.getSelectionModel().getSelectedIndex();
        if (index == 3) {
            // 自定义难度
            showCustomDifficultyDialog();
        } else {
            startNewGame();
        }
    }

    /**
     * 开始新游戏
     */
    private void startNewGame() {
        GameConfig config = getSelectedConfig();
        if (config != null) {
            controller.startNewGame(config);
        }
    }

    /**
     * 获取选中的难度配置
     */
    private GameConfig getSelectedConfig() {
        int index = difficultyComboBox.getSelectionModel().getSelectedIndex();
        switch (index) {
            case 0: return GameConfig.easy();
            case 1: return GameConfig.medium();
            case 2: return GameConfig.hard();
            default: return GameConfig.easy();
        }
    }

    /**
     * 显示自定义难度对话框
     */
    private void showCustomDifficultyDialog() {
        Dialog<GameConfig> dialog = new Dialog<>();
        dialog.setTitle("自定义难度");
        dialog.setHeaderText("设置自定义游戏参数");
        dialog.initOwner(stage);
        
        // 设置按钮类型
        ButtonType confirmButtonType = new ButtonType("确定", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);
        
        // 创建输入表单
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField rowsField = new TextField("16");
        TextField colsField = new TextField("16");
        TextField minesField = new TextField("40");
        
        rowsField.setPromptText("行数 (5-30)");
        colsField.setPromptText("列数 (5-50)");
        minesField.setPromptText("地雷数");
        
        grid.add(new Label("行数:"), 0, 0);
        grid.add(rowsField, 1, 0);
        grid.add(new Label("列数:"), 0, 1);
        grid.add(colsField, 1, 1);
        grid.add(new Label("地雷数:"), 0, 2);
        grid.add(minesField, 1, 2);
        
        Label tipsLabel = new Label("提示：行数5-30，列数5-50\n地雷数不超过总格子数的40%");
        tipsLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");
        grid.add(tipsLabel, 0, 3, 2, 1);
        
        dialog.getDialogPane().setContent(grid);
        
        // 添加样式
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(UIThemeUtil.getBootstrapStylesheet());
        
        // 设置结果转换器
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == confirmButtonType) {
                try {
                    int rows = Integer.parseInt(rowsField.getText());
                    int cols = Integer.parseInt(colsField.getText());
                    int mines = Integer.parseInt(minesField.getText());
                    
                    // 验证输入合理性
                    if (rows < 5 || rows > 30) {
                        showErrorDialog("行数必须在 5 到 30 之间！");
                        return null;
                    }
                    if (cols < 5 || cols > 50) {
                        showErrorDialog("列数必须在 5 到 50 之间！");
                        return null;
                    }
                    int totalCells = rows * cols;
                    int maxMines = (int) (totalCells * 0.4);
                    if (mines < 1 || mines > maxMines) {
                        showErrorDialog("地雷数必须在 1 到 " + maxMines + " 之间！\n（总格子数的40%）");
                        return null;
                    }
                    
                    return new GameConfig(rows, cols, mines);
                } catch (NumberFormatException e) {
                    showErrorDialog("请输入有效的数字！");
                    return null;
                }
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(config -> {
            // 更新下拉框显示
            String customText = String.format("⚙️ 自定义 (%d×%d, %d雷)", 
                config.getRows(), config.getCols(), config.getMineCount());
            
            // 检查是否已存在自定义选项，如果存在则更新，否则添加
            if (difficultyComboBox.getItems().size() > 4) {
                difficultyComboBox.getItems().set(4, customText);
            } else {
                difficultyComboBox.getItems().add(customText);
            }
            
            difficultyComboBox.setValue(customText);
            controller.startNewGame(config);
        });
        
        // 如果取消，恢复到之前的选择
        if (dialog.getResult() == null) {
            // 恢复到上一个非自定义选项
            if (difficultyComboBox.getValue().startsWith("⚙️ 自定义") && 
                !difficultyComboBox.getValue().contains("×")) {
                difficultyComboBox.setValue("🟢 初级 (9×9, 10雷)");
            }
        }
    }

    /**
     * 显示错误对话框
     */
    private void showErrorDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("输入错误");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(stage);
        
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(UIThemeUtil.getBootstrapStylesheet());
        
        alert.showAndWait();
    }

    /**
     * 显示排行榜
     */
    private void showLeaderboard() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("排行榜");
        dialog.setHeaderText("🏆 最快通关记录");
        dialog.initOwner(stage);
        
        // 创建选项卡面板
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        // 添加各个难度的排行榜
        addLeaderboardTab(tabPane, "初级", GameConfig.easy(), false);
        addLeaderboardTab(tabPane, "中级", GameConfig.medium(), false);
        addLeaderboardTab(tabPane, "高级", GameConfig.hard(), false);
        
        // 添加自定义难度排行榜
        addCustomLeaderboardTab(tabPane);
        
        dialog.getDialogPane().setContent(tabPane);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefSize(700, 450);
        
        // 添加样式
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(UIThemeUtil.getBootstrapStylesheet());
        
        dialog.showAndWait();
    }

    /**
     * 添加排行榜标签页
     */
    private void addLeaderboardTab(TabPane tabPane, String title, GameConfig config, boolean showConfig) {
        Tab tab = new Tab(title);
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        
        LeaderboardService leaderboard = controller.getLeaderboardService();
        String difficultyKey = LeaderboardService.getDifficultyKey(config);
        java.util.List<LeaderboardService.ScoreEntry> scores = leaderboard.getLeaderboard(difficultyKey);
        
        if (scores.isEmpty()) {
            Label emptyLabel = new Label("暂无记录");
            emptyLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
            content.getChildren().add(emptyLabel);
        } else {
            // 创建表格
            GridPane grid = new GridPane();
            grid.setHgap(20);
            grid.setVgap(10);
            grid.setStyle("-fx-padding: 10;");
            
            // 表头
            int colIndex = 0;
            Label rankHeader = new Label("排名");
            Label timeHeader = new Label("时间");
            Label dateHeader = new Label("日期");
            Label configHeader = showConfig ? new Label("配置") : null;
            
            rankHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            timeHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            dateHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            if (showConfig) {
                configHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            }
            
            grid.add(rankHeader, colIndex++, 0);
            grid.add(timeHeader, colIndex++, 0);
            if (showConfig) {
                grid.add(configHeader, colIndex++, 0);
            }
            grid.add(dateHeader, colIndex, 0);
            
            // 添加数据
            for (int i = 0; i < scores.size(); i++) {
                LeaderboardService.ScoreEntry entry = scores.get(i);
                
                colIndex = 0;
                Label rankLabel = new Label("#" + entry.getRank());
                Label timeLabel = new Label(entry.getTimeString());
                Label dateLabel = new Label(entry.getDate());
                Label configLabel = showConfig ? new Label(entry.getConfigInfo()) : null;
                
                // 前三名使用特殊颜色
                String style = "-fx-font-size: 12px;";
                if (i == 0) {
                    style += " -fx-text-fill: #f39c12; -fx-font-weight: bold;"; // 金色
                } else if (i == 1) {
                    style += " -fx-text-fill: #95a5a6; -fx-font-weight: bold;"; // 银色
                } else if (i == 2) {
                    style += " -fx-text-fill: #cd7f32; -fx-font-weight: bold;"; // 铜色
                }
                
                rankLabel.setStyle(style);
                timeLabel.setStyle(style);
                dateLabel.setStyle(style);
                if (showConfig) {
                    configLabel.setStyle(style);
                }
                
                grid.add(rankLabel, colIndex++, i + 1);
                grid.add(timeLabel, colIndex++, i + 1);
                if (showConfig) {
                    grid.add(configLabel, colIndex++, i + 1);
                }
                grid.add(dateLabel, colIndex, i + 1);
            }
            
            ScrollPane scrollPane = new ScrollPane(grid);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: transparent;");
            
            content.getChildren().add(scrollPane);
        }
        
        tab.setContent(content);
        tabPane.getTabs().add(tab);
    }

    /**
     * 添加自定义难度排行榜
     */
    private void addCustomLeaderboardTab(TabPane tabPane) {
        Tab tab = new Tab("自定义");
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        
        LeaderboardService leaderboard = controller.getLeaderboardService();
        java.util.List<LeaderboardService.ScoreEntry> allCustomScores = leaderboard.getAllCustomScores();
        
        if (allCustomScores.isEmpty()) {
            Label emptyLabel = new Label("暂无自定义难度记录");
            emptyLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
            content.getChildren().add(emptyLabel);
        } else {
            // 创建表格
            GridPane grid = new GridPane();
            grid.setHgap(20);
            grid.setVgap(10);
            grid.setStyle("-fx-padding: 10;");
            
            // 表头
            Label rankHeader = new Label("排名");
            Label timeHeader = new Label("时间");
            Label configHeader = new Label("配置");
            Label dateHeader = new Label("日期");
            
            rankHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            timeHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            configHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            dateHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
            
            grid.add(rankHeader, 0, 0);
            grid.add(timeHeader, 1, 0);
            grid.add(configHeader, 2, 0);
            grid.add(dateHeader, 3, 0);
            
            // 添加数据
            for (int i = 0; i < allCustomScores.size(); i++) {
                LeaderboardService.ScoreEntry entry = allCustomScores.get(i);
                
                Label rankLabel = new Label("#" + entry.getRank());
                Label timeLabel = new Label(entry.getTimeString());
                Label configLabel = new Label(entry.getConfigInfo());
                Label dateLabel = new Label(entry.getDate());
                
                // 前三名使用特殊颜色
                String style = "-fx-font-size: 12px;";
                if (i == 0) {
                    style += " -fx-text-fill: #f39c12; -fx-font-weight: bold;"; // 金色
                } else if (i == 1) {
                    style += " -fx-text-fill: #95a5a6; -fx-font-weight: bold;"; // 银色
                } else if (i == 2) {
                    style += " -fx-text-fill: #cd7f32; -fx-font-weight: bold;"; // 铜色
                }
                
                rankLabel.setStyle(style);
                timeLabel.setStyle(style);
                configLabel.setStyle(style);
                dateLabel.setStyle(style);
                
                grid.add(rankLabel, 0, i + 1);
                grid.add(timeLabel, 1, i + 1);
                grid.add(configLabel, 2, i + 1);
                grid.add(dateLabel, 3, i + 1);
            }
            
            ScrollPane scrollPane = new ScrollPane(grid);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background-color: transparent;");
            
            content.getChildren().add(scrollPane);
        }
        
        tab.setContent(content);
        tabPane.getTabs().add(tab);
    }

    /**
     * 初始化游戏网格视图
     */
    private void initializeGameGrid() {
        GameBoard board = controller.getGameBoard();
        if (board == null) return;

        GameConfig config = board.getConfig();
        
        // 创建游戏网格容器
        VBox gridContainer = new VBox(10);
        gridContainer.setAlignment(Pos.CENTER);
        gridContainer.setPadding(new Insets(20));

        // 创建网格面板
        gameGrid = new GridPane();
        gameGrid.setAlignment(Pos.CENTER);
        gameGrid.setHgap(2);
        gameGrid.setVgap(2);
        gameGrid.setStyle("-fx-background-color: #7f8c8d; " +
                         "-fx-padding: 5; " +
                         "-fx-background-radius: 10; " +
                         "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 15, 0, 0, 5);");

        cellViews = new CellView[config.getRows()][config.getCols()];

        // 创建所有格子视图
        for (int row = 0; row < config.getRows(); row++) {
            for (int col = 0; col < config.getCols(); col++) {
                Cell cell = board.getCell(row, col);
                CellView cellView = new CellView(cell, new CellView.CellClickHandler() {
                    @Override
                    public void onLeftClick(int r, int c) {
                        controller.handleCellClick(r, c);
                    }

                    @Override
                    public void onRightClick(int r, int c) {
                        controller.handleCellFlag(r, c);
                    }

                    @Override
                    public void onQuickReveal(int r, int c) {
                        controller.handleQuickReveal(r, c);
                    }
                });
                cellViews[row][col] = cellView;
                gameGrid.add(cellView, col, row);
            }
        }

        gridContainer.getChildren().add(gameGrid);
        root.setCenter(gridContainer);
        
        // 更新进度条
        updateProgressBar();
    }

    /**
     * 更新进度条
     */
    private void updateProgressBar() {
        GameBoard board = controller.getGameBoard();
        if (board != null) {
            GameConfig config = board.getConfig();
            int totalCells = config.getRows() * config.getCols() - config.getMineCount();
            double progress = totalCells > 0 ? (double) board.getRevealedCount() / totalCells : 0;
            progressBar.setProgress(progress);
        }
    }

    /**
     * 显示联机模式
     */
    private void showOnlineMode() {
        OnlineSetupDialog dialog = new OnlineSetupDialog(stage);
        dialog.showAndWait().ifPresent(gameInfo -> {
            // 打开联机游戏窗口
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("联机模式");
            info.setHeaderText("连接成功！");
            info.setContentText(gameInfo.isHost() ? 
                "你是主机，等待对手准备..." : 
                "已连接到主机，等待对手准备...");
            info.initOwner(stage);
            info.showAndWait();
            
            // TODO: 打开联机游戏界面
            // 这里可以创建一个新的Stage显示联机游戏
        });
    }

    /**
     * 显示帮助对话框
     */
    private void showHelpDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("游戏帮助");
        alert.setHeaderText("🎮 扫雷游戏规则");
        alert.setContentText(
            "🖱️ 左键点击：翻开格子\n" +
            "🖱️ 右键点击：标记/取消标记地雷\n" +
            "🎯 同时按左右键：快速扫雷\n" +
            "💣 注意：点到地雷游戏结束\n" +
            "🔢 数字：表示周围地雷数量\n" +
            "🌐 联机模式：本地竞速对战\n\n" +
            "祝你游戏愉快！"
        );
        alert.initOwner(stage);
        
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(UIThemeUtil.getBootstrapStylesheet());
        dialogPane.getStyleClass().add("alert");
        
        alert.showAndWait();
    }

    // ========== 实现GameStateObserver接口 ==========

    @Override
    public void onCellUpdated(int row, int col) {
        if (cellViews != null) {
            updateAllCells();
            updateProgressBar();
        }
    }

    @Override
    public void onGameStateChanged(GameBoard.GameState newState) {
        switch (newState) {
            case READY:
                gameStatusLabel.setText("准备开始");
                gameStatusLabel.setStyle("-fx-text-fill: white;");
                resetTimer();
                break;
            case PLAYING:
                gameStatusLabel.setText("游戏中");
                gameStatusLabel.setStyle("-fx-text-fill: #f1c40f;");
                startTimer();
                playStatusAnimation();
                break;
            case WON:
                gameStatusLabel.setText("胜利！🎉");
                gameStatusLabel.setStyle("-fx-text-fill: #2ecc71;");
                stopTimer();
                showWinNotification();
                playWinAnimation();
                saveScoreToLeaderboard();
                break;
            case LOST:
                gameStatusLabel.setText("失败");
                gameStatusLabel.setStyle("-fx-text-fill: #e74c3c;");
                stopTimer();
                showLoseNotification();
                playShakeAnimation();
                break;
        }
        updateAllCells();
        updateProgressBar();
    }

    @Override
    public void onRemainingMinesChanged(int remaining) {
        mineCountLabel.setText(String.valueOf(remaining));
    }

    @Override
    public void onGameReset() {
        initializeGameGrid();
        GameBoard board = controller.getGameBoard();
        if (board != null) {
            mineCountLabel.setText(String.valueOf(board.getRemainingMines()));
            gameStatusLabel.setText("准备开始");
            gameStatusLabel.setStyle("-fx-text-fill: white;");
            progressBar.setProgress(0);
        }
        
        // 重置计时器
        resetTimer();
        
        // 自动调整窗口大小以适应新的游戏网格
        if (stage != null) {
            javafx.application.Platform.runLater(() -> {
                stage.sizeToScene();
                stage.centerOnScreen();
            });
        }
    }

    /**
     * 更新所有格子视图
     */
    private void updateAllCells() {
        if (cellViews != null) {
            for (CellView[] row : cellViews) {
                for (CellView cellView : row) {
                    cellView.updateDisplay();
                }
            }
        }
    }

    /**
     * 显示胜利通知
     */
    private void showWinNotification() {
        Notifications.create()
            .title("🎉 恭喜胜利！")
            .text("你成功扫除了所有地雷！")
            .position(Pos.TOP_CENTER)
            .showInformation();
    }

    /**
     * 显示失败通知
     */
    private void showLoseNotification() {
        Notifications.create()
            .title("💥 游戏结束")
            .text("很遗憾，你踩到地雷了！")
            .position(Pos.TOP_CENTER)
            .showWarning();
    }

    /**
     * 保存成绩到排行榜
     */
    private void saveScoreToLeaderboard() {
        GameBoard board = controller.getGameBoard();
        if (board != null && elapsedSeconds > 0) {
            GameConfig config = board.getConfig();
            String difficultyKey = LeaderboardService.getDifficultyKey(config);
            String difficultyName = LeaderboardService.getDifficultyName(config);
            String configInfo = LeaderboardService.getConfigInfo(config);
            
            LeaderboardService leaderboard = controller.getLeaderboardService();
            boolean isNewRecord = leaderboard.isNewRecord(difficultyKey, elapsedSeconds);
            
            // 保存成绩，包含配置信息
            leaderboard.saveScore(difficultyKey, elapsedSeconds, configInfo);
            
            if (isNewRecord) {
                // 延迟显示新记录通知
                javafx.application.Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("新记录！");
                    alert.setHeaderText("🎉 恭喜！你创造了新记录！");
                    alert.setContentText(String.format("难度: %s\n时间: %s", 
                        difficultyName, timerLabel.getText()));
                    alert.initOwner(stage);
                    
                    DialogPane dialogPane = alert.getDialogPane();
                    dialogPane.getStylesheets().add(UIThemeUtil.getBootstrapStylesheet());
                    
                    alert.showAndWait();
                });
            }
        }
    }

    // ========== 动画效果 ==========

    /**
     * 游戏开始时的状态动画
     */
    private void playStatusAnimation() {
        if (gameStatusLabel != null) {
            FadeTransition fade = new FadeTransition(Duration.millis(300), gameStatusLabel);
            fade.setFromValue(0.3);
            fade.setToValue(1.0);
            fade.play();
        }
    }

    /**
     * 胜利动画
     */
    private void playWinAnimation() {
        if (gameGrid != null) {
            // 缩放动画
            ScaleTransition scale = new ScaleTransition(Duration.millis(500), gameGrid);
            scale.setFromX(1.0);
            scale.setFromY(1.0);
            scale.setToX(1.05);
            scale.setToY(1.05);
            scale.setAutoReverse(true);
            scale.setCycleCount(2);
            
            // 渐变动画
            FadeTransition fade = new FadeTransition(Duration.millis(200), gameStatusLabel);
            fade.setFromValue(0.5);
            fade.setToValue(1.0);
            fade.setCycleCount(3);
            fade.setAutoReverse(true);
            
            ParallelTransition parallel = new ParallelTransition(scale, fade);
            parallel.play();
        }
    }

    /**
     * 失败时的震动动画
     */
    private void playShakeAnimation() {
        if (gameGrid != null) {
            double originalX = gameGrid.getTranslateX();
            
            Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(gameGrid.translateXProperty(), originalX)),
                new KeyFrame(Duration.millis(50), new KeyValue(gameGrid.translateXProperty(), originalX - 10)),
                new KeyFrame(Duration.millis(100), new KeyValue(gameGrid.translateXProperty(), originalX + 10)),
                new KeyFrame(Duration.millis(150), new KeyValue(gameGrid.translateXProperty(), originalX - 10)),
                new KeyFrame(Duration.millis(200), new KeyValue(gameGrid.translateXProperty(), originalX + 10)),
                new KeyFrame(Duration.millis(250), new KeyValue(gameGrid.translateXProperty(), originalX))
            );
            timeline.play();
        }
    }
}
