package hbnu.project.ergoutreeminesweeper.view;

import hbnu.project.ergoutreeminesweeper.network.NetworkService;
import hbnu.project.ergoutreeminesweeper.util.UIThemeUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * 联机设置对话框
 * 用于创建或加入联机游戏
 */
public class OnlineSetupDialog extends Dialog<OnlineGameInfo> {
    
    private final Stage owner;
    private NetworkService networkService;
    
    public OnlineSetupDialog(Stage owner) {
        this.owner = owner;
        
        setTitle("联机模式");
        setHeaderText("选择游戏模式");
        initOwner(owner);
        
        createContent();
        
        // 添加样式
        getDialogPane().getStylesheets().add(UIThemeUtil.getBootstrapStylesheet());
    }
    
    private void createContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.CENTER);
        
        Label titleLabel = new Label("🌐 本地联机竞速");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        Label descLabel = new Label("两位玩家同时开始，相同地雷布局，看谁先完成！");
        descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        
        // 创建或加入选择
        VBox choiceBox = new VBox(15);
        choiceBox.setAlignment(Pos.CENTER);
        
        Button createButton = new Button("🏠 创建房间（作为主机）");
        createButton.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");
        createButton.setPrefWidth(250);
        createButton.setOnAction(e -> showHostDialog());
        
        Button joinButton = new Button("🔗 加入房间（作为客户端）");
        joinButton.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");
        joinButton.setPrefWidth(250);
        joinButton.setOnAction(e -> showClientDialog());
        
        choiceBox.getChildren().addAll(createButton, joinButton);
        
        content.getChildren().addAll(titleLabel, descLabel, choiceBox);
        
        getDialogPane().setContent(content);
        getDialogPane().getButtonTypes().add(ButtonType.CANCEL);
    }
    
    /**
     * 显示主机对话框
     */
    private void showHostDialog() {
        Dialog<Void> hostDialog = new Dialog<>();
        hostDialog.setTitle("创建房间");
        hostDialog.setHeaderText("等待对手加入");
        hostDialog.initOwner(owner);
        
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.CENTER);
        
        String localIP = NetworkService.getLocalIP();
        Label ipLabel = new Label("你的IP地址: " + localIP);
        ipLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        Label portLabel = new Label("端口: 8888");
        portLabel.setStyle("-fx-font-size: 12px;");
        
        Label infoLabel = new Label("请告知对手使用此IP地址连接");
        infoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");
        
        ProgressIndicator progress = new ProgressIndicator();
        progress.setPrefSize(50, 50);
        
        Label statusLabel = new Label("等待对手连接...");
        statusLabel.setStyle("-fx-font-size: 12px;");
        
        content.getChildren().addAll(ipLabel, portLabel, infoLabel, progress, statusLabel);
        
        hostDialog.getDialogPane().setContent(content);
        hostDialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL);
        hostDialog.getDialogPane().getStylesheets().add(UIThemeUtil.getBootstrapStylesheet());
        
        // 启动服务器
        networkService = new NetworkService();
        new Thread(() -> {
            if (networkService.startServer()) {
                // 等待连接
                while (!networkService.isConnected()) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                
                // 连接成功
                javafx.application.Platform.runLater(() -> {
                    hostDialog.setResult(null);
                    hostDialog.close();
                    setResult(new OnlineGameInfo(networkService, true));
                    close();
                });
            }
        }).start();
        
        hostDialog.setOnCloseRequest(e -> {
            if (!networkService.isConnected()) {
                networkService.close();
            }
        });
        
        hostDialog.showAndWait();
    }
    
    /**
     * 显示客户端对话框
     */
    private void showClientDialog() {
        Dialog<String> clientDialog = new Dialog<>();
        clientDialog.setTitle("加入房间");
        clientDialog.setHeaderText("输入主机IP地址");
        clientDialog.initOwner(owner);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField ipField = new TextField("127.0.0.1");
        ipField.setPromptText("主机IP地址");
        
        Label statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: #e74c3c;");
        
        grid.add(new Label("IP地址:"), 0, 0);
        grid.add(ipField, 1, 0);
        grid.add(statusLabel, 0, 1, 2, 1);
        
        clientDialog.getDialogPane().setContent(grid);
        
        ButtonType connectButtonType = new ButtonType("连接", ButtonBar.ButtonData.OK_DONE);
        clientDialog.getDialogPane().getButtonTypes().addAll(connectButtonType, ButtonType.CANCEL);
        clientDialog.getDialogPane().getStylesheets().add(UIThemeUtil.getBootstrapStylesheet());
        
        clientDialog.setResultConverter(dialogButton -> {
            if (dialogButton == connectButtonType) {
                return ipField.getText();
            }
            return null;
        });
        
        clientDialog.showAndWait().ifPresent(ip -> {
            // 尝试连接
            networkService = new NetworkService();
            
            ProgressIndicator progress = new ProgressIndicator();
            progress.setPrefSize(40, 40);
            
            VBox progressBox = new VBox(10);
            progressBox.setAlignment(Pos.CENTER);
            progressBox.setPadding(new Insets(20));
            Label connectingLabel = new Label("正在连接...");
            progressBox.getChildren().addAll(progress, connectingLabel);
            
            Dialog<Void> connectingDialog = new Dialog<>();
            connectingDialog.setTitle("连接中");
            connectingDialog.initOwner(owner);
            connectingDialog.getDialogPane().setContent(progressBox);
            connectingDialog.getDialogPane().getButtonTypes().add(ButtonType.CANCEL);
            connectingDialog.getDialogPane().getStylesheets().add(UIThemeUtil.getBootstrapStylesheet());
            
            new Thread(() -> {
                boolean connected = networkService.connectToServer(ip);
                
                javafx.application.Platform.runLater(() -> {
                    connectingDialog.close();
                    
                    if (connected) {
                        setResult(new OnlineGameInfo(networkService, false));
                        close();
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("连接失败");
                        alert.setHeaderText(null);
                        alert.setContentText("无法连接到主机，请检查IP地址和网络连接");
                        alert.initOwner(owner);
                        alert.showAndWait();
                    }
                });
            }).start();
            
            connectingDialog.showAndWait();
        });
    }
    
}

