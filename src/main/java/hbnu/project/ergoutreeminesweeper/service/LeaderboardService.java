package hbnu.project.ergoutreeminesweeper.service;

import hbnu.project.ergoutreeminesweeper.model.GameConfig;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

/**
 * 排行榜服务
 * 使用Java Preferences API存储最快通关时间
 */
public class LeaderboardService {
    private static final Preferences prefs = Preferences.userNodeForPackage(LeaderboardService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int MAX_RECORDS = 10; // 每个难度保存前10名

    /**
     * 记录成绩
     */
    public void saveScore(String difficulty, int seconds) {
        saveScore(difficulty, seconds, null);
    }
    
    /**
     * 记录成绩（支持自定义难度配置信息）
     */
    public void saveScore(String difficulty, int seconds, String configInfo) {
        String key = "leaderboard_" + difficulty;
        String dateKey = "leaderboard_date_" + difficulty;
        String configKey = "leaderboard_config_" + difficulty;
        
        // 获取现有记录
        List<Integer> scores = getScores(difficulty);
        List<String> dates = getDates(difficulty);
        List<String> configs = getConfigs(difficulty);
        
        // 插入新成绩
        String currentDate = LocalDateTime.now().format(DATE_FORMATTER);
        int insertIndex = findInsertIndex(scores, seconds);
        
        if (insertIndex < MAX_RECORDS) {
            scores.add(insertIndex, seconds);
            dates.add(insertIndex, currentDate);
            configs.add(insertIndex, configInfo != null ? configInfo : "");
            
            // 保持最多10条记录
            if (scores.size() > MAX_RECORDS) {
                scores = scores.subList(0, MAX_RECORDS);
                dates = dates.subList(0, MAX_RECORDS);
                configs = configs.subList(0, MAX_RECORDS);
            }
            
            // 保存到Preferences
            saveScores(key, scores);
            saveDates(dateKey, dates);
            saveConfigs(configKey, configs);
        }
    }

    /**
     * 获取排行榜
     */
    public List<ScoreEntry> getLeaderboard(String difficulty) {
        List<Integer> scores = getScores(difficulty);
        List<String> dates = getDates(difficulty);
        List<String> configs = getConfigs(difficulty);
        
        List<ScoreEntry> entries = new ArrayList<>();
        for (int i = 0; i < scores.size(); i++) {
            String config = i < configs.size() ? configs.get(i) : "";
            entries.add(new ScoreEntry(i + 1, scores.get(i), dates.get(i), config));
        }
        
        return entries;
    }
    
    /**
     * 获取所有自定义难度的成绩
     */
    public List<ScoreEntry> getAllCustomScores() {
        List<ScoreEntry> allScores = new ArrayList<>();
        
        // 获取所有以custom_开头的key
        try {
            String[] keys = prefs.keys();
            for (String key : keys) {
                if (key.startsWith("leaderboard_custom_")) {
                    String difficulty = key.replace("leaderboard_", "");
                    List<ScoreEntry> scores = getLeaderboard(difficulty);
                    allScores.addAll(scores);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 按时间排序（最快的在前面）
        allScores.sort((a, b) -> Integer.compare(a.getSeconds(), b.getSeconds()));
        
        // 重新分配排名
        for (int i = 0; i < allScores.size(); i++) {
            allScores.set(i, new ScoreEntry(i + 1, allScores.get(i).getSeconds(), 
                allScores.get(i).getDate(), allScores.get(i).getConfigInfo()));
        }
        
        // 只保留前MAX_RECORDS条
        if (allScores.size() > MAX_RECORDS) {
            allScores = allScores.subList(0, MAX_RECORDS);
        }
        
        return allScores;
    }

    /**
     * 检查是否打破记录
     */
    public boolean isNewRecord(String difficulty, int seconds) {
        List<Integer> scores = getScores(difficulty);
        if (scores.isEmpty() || scores.size() < MAX_RECORDS) {
            return true;
        }
        return seconds < scores.get(scores.size() - 1);
    }

    /**
     * 获取最佳成绩
     */
    public Integer getBestScore(String difficulty) {
        List<Integer> scores = getScores(difficulty);
        return scores.isEmpty() ? null : scores.get(0);
    }

    /**
     * 清除某个难度的排行榜
     */
    public void clearLeaderboard(String difficulty) {
        String key = "leaderboard_" + difficulty;
        String dateKey = "leaderboard_date_" + difficulty;
        prefs.remove(key);
        prefs.remove(dateKey);
    }

    /**
     * 从Preferences获取成绩列表
     */
    private List<Integer> getScores(String difficulty) {
        String key = "leaderboard_" + difficulty;
        String data = prefs.get(key, "");
        
        List<Integer> scores = new ArrayList<>();
        if (!data.isEmpty()) {
            String[] parts = data.split(",");
            for (String part : parts) {
                try {
                    scores.add(Integer.parseInt(part.trim()));
                } catch (NumberFormatException e) {
                    // 忽略无效数据
                }
            }
        }
        return scores;
    }

    /**
     * 从Preferences获取日期列表
     */
    private List<String> getDates(String difficulty) {
        String dateKey = "leaderboard_date_" + difficulty;
        String data = prefs.get(dateKey, "");
        
        List<String> dates = new ArrayList<>();
        if (!data.isEmpty()) {
            String[] parts = data.split("\\|");
            for (String part : parts) {
                dates.add(part.trim());
            }
        }
        return dates;
    }
    
    /**
     * 从Preferences获取配置信息列表
     */
    private List<String> getConfigs(String difficulty) {
        String configKey = "leaderboard_config_" + difficulty;
        String data = prefs.get(configKey, "");
        
        List<String> configs = new ArrayList<>();
        if (!data.isEmpty()) {
            String[] parts = data.split("\\|");
            for (String part : parts) {
                configs.add(part.trim());
            }
        }
        return configs;
    }

    /**
     * 保存成绩列表到Preferences
     */
    private void saveScores(String key, List<Integer> scores) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < scores.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(scores.get(i));
        }
        prefs.put(key, sb.toString());
    }

    /**
     * 保存日期列表到Preferences
     */
    private void saveDates(String key, List<String> dates) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < dates.size(); i++) {
            if (i > 0) sb.append("|");
            sb.append(dates.get(i));
        }
        prefs.put(key, sb.toString());
    }
    
    /**
     * 保存配置信息列表到Preferences
     */
    private void saveConfigs(String key, List<String> configs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < configs.size(); i++) {
            if (i > 0) sb.append("|");
            sb.append(configs.get(i));
        }
        prefs.put(key, sb.toString());
    }

    /**
     * 查找插入位置（保持升序）
     */
    private int findInsertIndex(List<Integer> scores, int newScore) {
        for (int i = 0; i < scores.size(); i++) {
            if (newScore < scores.get(i)) {
                return i;
            }
        }
        return scores.size();
    }

    /**
     * 获取难度标识
     */
    public static String getDifficultyKey(GameConfig config) {
        // 判断是否为标准难度
        if (config.equals(GameConfig.easy()) || 
            config.equals(GameConfig.medium()) || 
            config.equals(GameConfig.hard())) {
            return config.getRows() + "x" + config.getCols() + "x" + config.getMineCount();
        } else {
            // 自定义难度使用custom_前缀
            return "custom_" + config.getRows() + "x" + config.getCols() + "x" + config.getMineCount();
        }
    }
    
    /**
     * 获取配置信息字符串
     */
    public static String getConfigInfo(GameConfig config) {
        return config.getRows() + "×" + config.getCols() + ", " + config.getMineCount() + "雷";
    }

    /**
     * 获取难度显示名称
     */
    public static String getDifficultyName(GameConfig config) {
        if (config.equals(GameConfig.easy())) {
            return "初级";
        } else if (config.equals(GameConfig.medium())) {
            return "中级";
        } else if (config.equals(GameConfig.hard())) {
            return "高级";
        } else {
            return "自定义 (" + config.getRows() + "×" + config.getCols() + ", " + config.getMineCount() + "雷)";
        }
    }

    /**
     * 成绩记录
     */
    public static class ScoreEntry {
        private final int rank;
        private final int seconds;
        private final String date;
        private final String configInfo;

        public ScoreEntry(int rank, int seconds, String date) {
            this(rank, seconds, date, "");
        }

        public ScoreEntry(int rank, int seconds, String date, String configInfo) {
            this.rank = rank;
            this.seconds = seconds;
            this.date = date;
            this.configInfo = configInfo;
        }

        public int getRank() {
            return rank;
        }

        public int getSeconds() {
            return seconds;
        }

        public String getDate() {
            return date;
        }

        public String getConfigInfo() {
            return configInfo;
        }

        public String getTimeString() {
            int minutes = seconds / 60;
            int secs = seconds % 60;
            return String.format("%02d:%02d", minutes, secs);
        }
    }
}

