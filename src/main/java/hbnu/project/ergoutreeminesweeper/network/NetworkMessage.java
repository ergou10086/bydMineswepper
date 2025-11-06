package hbnu.project.ergoutreeminesweeper.network;

import java.io.Serializable;

/**
 * 网络消息类
 * 用于联机模式的通信
 */
public class NetworkMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum MessageType {
        READY,          // 准备就绪
        START_GAME,     // 开始游戏
        GAME_STATE,     // 游戏状态更新
        WIN,            // 胜利
        LOSE,           // 失败
        DISCONNECT,     // 断开连接
        CHAT            // 聊天消息
    }
    
    private final MessageType type;
    private final Object data;
    
    public NetworkMessage(MessageType type) {
        this(type, null);
    }
    
    public NetworkMessage(MessageType type, Object data) {
        this.type = type;
        this.data = data;
    }
    
    public MessageType getType() {
        return type;
    }
    
    public Object getData() {
        return data;
    }
    
    @Override
    public String toString() {
        return "NetworkMessage{type=" + type + ", data=" + data + "}";
    }
}

