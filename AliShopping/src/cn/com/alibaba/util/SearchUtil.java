package cn.com.alibaba.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * SearchUtil 搜索工具类，用于实现语义联想和拼写纠错
 * 
 * @author hadoop
 * 
 */
public class SearchUtil {
    // 常见拼写错误映射表
    private static final Map<String, String> SPELLING_CORRECTION_MAP = new HashMap<>();
    
    // 商品分类关键词映射表
    private static final Map<String, List<String>> CATEGORY_KEYWORDS_MAP = new HashMap<>();
    
    // 初始化拼写错误映射表
    static {
        SPELLING_CORRECTION_MAP.put("iphon", "iphone");
        SPELLING_CORRECTION_MAP.put("ipone", "iphone");
        SPELLING_CORRECTION_MAP.put("samsungg", "samsung");
        SPELLING_CORRECTION_MAP.put("samsng", "samsung");
        SPELLING_CORRECTION_MAP.put("huaweii", "huawei");
        SPELLING_CORRECTION_MAP.put("huawe", "huawei");
        SPELLING_CORRECTION_MAP.put("xiaomii", "xiaomi");
        SPELLING_CORRECTION_MAP.put("xiaom", "xiaomi");
        SPELLING_CORRECTION_MAP.put("laptop", "笔记本电脑");
        SPELLING_CORRECTION_MAP.put("notebook", "笔记本电脑");
        SPELLING_CORRECTION_MAP.put("phone", "手机");
        SPELLING_CORRECTION_MAP.put("mobile", "手机");
        SPELLING_CORRECTION_MAP.put("tv", "电视");
        SPELLING_CORRECTION_MAP.put("television", "电视");
    }
    
    // 初始化商品分类关键词映射表
    static {
        // 手机分类
        List<String> phoneKeywords = new ArrayList<>();
        phoneKeywords.add("手机");
        phoneKeywords.add("智能手机");
        phoneKeywords.add("移动电话");
        phoneKeywords.add("通讯设备");
        CATEGORY_KEYWORDS_MAP.put("手机", phoneKeywords);
        
        // 笔记本电脑分类
        List<String> laptopKeywords = new ArrayList<>();
        laptopKeywords.add("笔记本电脑");
        laptopKeywords.add("笔记本");
        laptopKeywords.add("电脑");
        laptopKeywords.add("便携式电脑");
        CATEGORY_KEYWORDS_MAP.put("笔记本电脑", laptopKeywords);
        
        // 电视分类
        List<String> tvKeywords = new ArrayList<>();
        tvKeywords.add("电视");
        tvKeywords.add("电视机");
        tvKeywords.add("智能电视");
        tvKeywords.add("平板电视");
        CATEGORY_KEYWORDS_MAP.put("电视", tvKeywords);
        
        // 家电分类
        List<String> homeApplianceKeywords = new ArrayList<>();
        homeApplianceKeywords.add("家电");
        homeApplianceKeywords.add("家用电器");
        homeApplianceKeywords.add("厨房电器");
        homeApplianceKeywords.add("生活电器");
        CATEGORY_KEYWORDS_MAP.put("家电", homeApplianceKeywords);
    }
    
    /**
     * 对搜索关键词进行拼写纠错
     * @param keyword 原始搜索关键词
     * @return 纠错后的关键词
     */
    public static String correctSpelling(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return keyword;
        }
        
        // 去除关键词两端的空格
        keyword = keyword.trim();
        
        // 检查是否在拼写错误映射表中
        if (SPELLING_CORRECTION_MAP.containsKey(keyword.toLowerCase())) {
            return SPELLING_CORRECTION_MAP.get(keyword.toLowerCase());
        }
        
        // 检查是否与映射表中的键相似（编辑距离为1）
        for (Map.Entry<String, String> entry : SPELLING_CORRECTION_MAP.entrySet()) {
            if (getEditDistance(keyword.toLowerCase(), entry.getKey()) == 1) {
                return entry.getValue();
            }
        }
        
        // 如果没有找到相似的关键词，返回原始关键词
        return keyword;
    }
    
    /**
     * 根据搜索关键词进行语义联想，返回相关的搜索建议
     * @param keyword 原始搜索关键词
     * @return 相关的搜索建议列表
     */
    public static List<String> getSemanticSuggestions(String keyword) {
        List<String> suggestions = new ArrayList<>();
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return suggestions;
        }
        
        // 去除关键词两端的空格
        keyword = keyword.trim();
        
        // 1. 添加原始关键词
        suggestions.add(keyword);
        
        // 2. 添加关键词的不同形式（如大小写、复数等）
        suggestions.add(keyword.toUpperCase());
        suggestions.add(keyword.toLowerCase());
        if (keyword.endsWith("s")) {
            suggestions.add(keyword.substring(0, keyword.length() - 1));
        } else {
            suggestions.add(keyword + "s");
        }
        
        // 3. 添加相关分类的关键词
        for (Map.Entry<String, List<String>> entry : CATEGORY_KEYWORDS_MAP.entrySet()) {
            for (String categoryKeyword : entry.getValue()) {
                if (categoryKeyword.contains(keyword) || keyword.contains(categoryKeyword)) {
                    suggestions.addAll(entry.getValue());
                    break;
                }
            }
        }
        
        // 4. 添加拼写纠错后的关键词
        String correctedKeyword = correctSpelling(keyword);
        if (!correctedKeyword.equals(keyword)) {
            suggestions.add(correctedKeyword);
        }
        
        // 5. 去重并返回
        return new ArrayList<>(new HashSet<>(suggestions));
    }
    
    /**
     * 计算两个字符串之间的编辑距离（Levenshtein距离）
     * @param s1 第一个字符串
     * @param s2 第二个字符串
     * @return 编辑距离
     */
    private static int getEditDistance(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();
        
        int[][] dp = new int[m + 1][n + 1];
        
        for (int i = 0; i <= m; i++) {
            dp[i][0] = i;
        }
        
        for (int j = 0; j <= n; j++) {
            dp[0][j] = j;
        }
        
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(Math.min(dp[i - 1][j], dp[i][j - 1]), dp[i - 1][j - 1]);
                }
            }
        }
        
        return dp[m][n];
    }
}