package hbnu.project.ergoutreeminesweeper.view;

import hbnu.project.ergoutreeminesweeper.network.NetworkService;

/**
 * 联机游戏信息
 */
public class OnlineGameInfo {
    private final NetworkService networkService;
    private final boolean isHost;
    
    public OnlineGameInfo(NetworkService networkService, boolean isHost) {
        this.networkService = networkService;
        this.isHost = isHost;
    }
    
    public NetworkService getNetworkService() {
        return networkService;
    }
    
    public boolean isHost() {
        return isHost;
    }
}

