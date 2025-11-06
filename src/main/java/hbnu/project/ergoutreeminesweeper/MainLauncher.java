package hbnu.project.ergoutreeminesweeper;

/**
 * 主启动类
 * 用于解决JavaFX打包运行时的模块问题
 * 某些环境下直接运行Application子类会报错，需要通过独立的main类启动
 */
public class MainLauncher {
    public static void main(String[] args) {
        MinesweeperApplication.main(args);
    }
}

