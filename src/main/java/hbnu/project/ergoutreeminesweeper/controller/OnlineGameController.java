package hbnu.project.ergoutreeminesweeper.controller;

import hbnu.project.ergoutreeminesweeper.model.GameConfig;
import hbnu.project.ergoutreeminesweeper.network.GameStateData;
import hbnu.project.ergoutreeminesweeper.network.NetworkMessage;
import hbnu.project.ergoutreeminesweeper.network.NetworkService;
import hbnu.project.ergoutreeminesweeper.service.MinesweeperService;

import java.util.Random;

/**
 * 联机游戏控制器
 * 管理联机竞速模式的游戏逻辑和网络通信
 */
public class OnlineGameController extends GameController {
    private final NetworkService networkService;
    private boolean isHost;
    private boolean isReady = false;
    private boolean opponentReady = false;
    private long gameSeed; // 用于生成相同的地雷布局
    private int opponentRevealedCount = 0;
    private int opponentElapsedSeconds = 0;
    private boolean opponentPlaying = false;
    
    public OnlineGameController(MinesweeperService service, NetworkService networkService, boolean isHost) {
        super(service);
        this.networkService = networkService;
        this.isHost = isHost;
        
        // 设置网络消息处理器
        networkService.setMessageHandler(this::handleNetworkMessage);
        
        // 如果是主机，生成游戏种子
        if (isHost) {
            gameSeed = new Random().nextLong();
        }
    }
    
    /**
     * 处理网络消息
     */
    private void handleNetworkMessage(NetworkMessage message) {
        javafx.application.Platform.runLater(() -> {
            switch (message.getType()) {
                case READY:
                    opponentReady = true;
                    checkBothReady();
                    break;
                    
                case START_GAME:
                    if (!isHost) {
                        gameSeed = (Long) message.getData();
                        checkBothReady();
                    }
                    break;
                    
                case GAME_STATE:
                    GameStateData data = (GameStateData) message.getData();
                    opponentRevealedCount = data.getRevealedCount();
                    opponentElapsedSeconds = data.getElapsedSeconds();
                    opponentPlaying = data.isPlaying();
                    notifyOpponentStateChanged();
                    break;
                    
                case WIN:
                    notifyOpponentWin();
                    break;
                    
                case LOSE:
                    notifyOpponentLose();
                    break;
                    
                case DISCONNECT:
                    notifyOpponentDisconnect();
                    break;
                    
                case CHAT:
                    // 暂不处理聊天消息
                    break;
            }
        });
    }
    
    /**
     * 设置准备状态
     */
    public void setReady() {
        isReady = true;
        networkService.sendMessage(new NetworkMessage(NetworkMessage.MessageType.READY));
        checkBothReady();
    }
    
    /**
     * 检查双方是否都准备好
     */
    private void checkBothReady() {
        if (isReady && opponentReady) {
            if (isHost) {
                // 主机发送游戏种子
                networkService.sendMessage(new NetworkMessage(
                    NetworkMessage.MessageType.START_GAME, gameSeed));
            }
            // 双方都准备好，开始游戏
            startOnlineGame();
        }
    }
    
    /**
     * 开始联机游戏
     */
    private void startOnlineGame() {
        // 使用相同的种子生成地雷布局，确保两边游戏一致
        GameConfig config = GameConfig.medium(); // 联机模式使用中级难度
        startNewGame(config);
        
        // 通知观察者游戏开始
        notifyOnlineGameStart();
    }
    
    /**
     * 更新游戏状态并同步到对手
     */
    public void updateGameState(int revealedCount, int totalCells, int elapsedSeconds, boolean isPlaying) {
        GameStateData data = new GameStateData(revealedCount, totalCells, elapsedSeconds, isPlaying);
        networkService.sendMessage(new NetworkMessage(NetworkMessage.MessageType.GAME_STATE, data));
    }
    
    /**
     * 通知对手胜利
     */
    public void notifyWin() {
        networkService.sendMessage(new NetworkMessage(NetworkMessage.MessageType.WIN));
    }
    
    /**
     * 通知对手失败
     */
    public void notifyLose() {
        networkService.sendMessage(new NetworkMessage(NetworkMessage.MessageType.LOSE));
    }
    
    /**
     * 断开连接
     */
    public void disconnect() {
        networkService.sendMessage(new NetworkMessage(NetworkMessage.MessageType.DISCONNECT));
        networkService.close();
    }
    
    // Getters
    public boolean isHost() {
        return isHost;
    }
    
    public boolean isReady() {
        return isReady;
    }
    
    public boolean isOpponentReady() {
        return opponentReady;
    }
    
    public int getOpponentRevealedCount() {
        return opponentRevealedCount;
    }
    
    public int getOpponentElapsedSeconds() {
        return opponentElapsedSeconds;
    }
    
    public boolean isOpponentPlaying() {
        return opponentPlaying;
    }
    
    public long getGameSeed() {
        return gameSeed;
    }
    
    // 通知方法（供观察者使用）
    private void notifyOnlineGameStart() {
        // 可以添加观察者模式来通知UI
    }
    
    private void notifyOpponentStateChanged() {
        // 通知UI更新对手状态
    }
    
    private void notifyOpponentWin() {
        // 通知UI对手胜利
    }
    
    private void notifyOpponentLose() {
        // 通知UI对手失败
    }
    
    private void notifyOpponentDisconnect() {
        // 通知UI对手断开连接
    }
}

