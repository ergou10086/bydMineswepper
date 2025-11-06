package hbnu.project.ergoutreeminesweeper.network;

import java.io.*;
import java.net.*;
import java.util.function.Consumer;

/**
 * 网络服务类
 * 处理Socket通信
 */
public class NetworkService {
    private static final int DEFAULT_PORT = 8888;
    
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Thread receiveThread;
    private Consumer<NetworkMessage> messageHandler;
    private boolean isRunning = false;
    
    /**
     * 设置消息处理器
     */
    public void setMessageHandler(Consumer<NetworkMessage> handler) {
        this.messageHandler = handler;
    }
    
    /**
     * 作为服务器启动（Host）
     */
    public boolean startServer() {
        return startServer(DEFAULT_PORT);
    }
    
    public boolean startServer(int port) {
        try {
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("服务器启动，等待连接... 端口: " + port);
            
            // 等待客户端连接（在新线程中）
            new Thread(() -> {
                try {
                    socket = serverSocket.accept();
                    System.out.println("客户端已连接: " + socket.getInetAddress());
                    initStreams();
                    serverSocket.close(); // 只接受一个连接
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();
            
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 作为客户端连接（Client）
     */
    public boolean connectToServer(String host) {
        return connectToServer(host, DEFAULT_PORT);
    }
    
    public boolean connectToServer(String host, int port) {
        try {
            System.out.println("连接到服务器: " + host + ":" + port);
            socket = new Socket(host, port);
            System.out.println("已连接到服务器");
            initStreams();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 初始化输入输出流
     */
    private void initStreams() throws IOException {
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
        
        isRunning = true;
        startReceiving();
    }
    
    /**
     * 开始接收消息
     */
    private void startReceiving() {
        receiveThread = new Thread(() -> {
            while (isRunning) {
                try {
                    NetworkMessage message = (NetworkMessage) in.readObject();
                    if (messageHandler != null) {
                        messageHandler.accept(message);
                    }
                } catch (EOFException | SocketException e) {
                    // 连接关闭
                    System.out.println("连接已关闭");
                    break;
                } catch (IOException | ClassNotFoundException e) {
                    if (isRunning) {
                        e.printStackTrace();
                    }
                    break;
                }
            }
        });
        receiveThread.setDaemon(true);
        receiveThread.start();
    }
    
    /**
     * 发送消息
     */
    public void sendMessage(NetworkMessage message) {
        if (out != null && isRunning) {
            try {
                out.writeObject(message);
                out.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * 是否已连接
     */
    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed() && isRunning;
    }
    
    /**
     * 关闭连接
     */
    public void close() {
        isRunning = false;
        
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        if (receiveThread != null) {
            receiveThread.interrupt();
        }
    }
    
    /**
     * 获取本机IP地址
     */
    public static String getLocalIP() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return "127.0.0.1";
        }
    }
}

