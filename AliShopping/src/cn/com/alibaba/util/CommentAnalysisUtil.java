package cn.com.alibaba.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.com.alibaba.web.model.Comment;

/**
 * CommentAnalysisUtil 评论分析工具类，用于提取好评关键词和差评热点
 * 
 * @author hadoop
 * 
 */
public class CommentAnalysisUtil {
    // 好评关键词列表
    private static final String[] POSITIVE_KEYWORDS = {
        "好", "不错", "很好", "非常好", "太棒了", "优秀", "满意", "喜欢", "推荐", "实惠",
        "质量好", "性价比高", "服务好", "物流快", "包装好", "正品", "好用", "美观", "实用"
    };
    
    // 差评关键词列表
    private static final String[] NEGATIVE_KEYWORDS = {
        "差", "不好", "很差", "非常差", "糟糕", "失望", "不满意", "不喜欢", "不推荐", "贵",
        "质量差", "性价比低", "服务差", "物流慢", "包装差", "假货", "不好用", "难看", "不实用"
    };
    
    /**
     * 分析商品评论，提取好评关键词和差评热点
     * @param comments 商品评论列表
     * @return 分析结果，包含好评关键词和差评热点
     */
    public static Map<String, Object> analyzeComments(List<Comment> comments) {
        Map<String, Object> analysisResult = new HashMap<>();
        
        // 统计好评关键词
        Map<String, Integer> positiveKeywordCount = new HashMap<>();
        // 统计差评关键词
        Map<String, Integer> negativeKeywordCount = new HashMap<>();
        
        // 初始化关键词统计
        for (String keyword : POSITIVE_KEYWORDS) {
            positiveKeywordCount.put(keyword, 0);
        }
        for (String keyword : NEGATIVE_KEYWORDS) {
            negativeKeywordCount.put(keyword, 0);
        }
        
        // 分析每条评论
        for (Comment comment : comments) {
            String content = comment.getContent();
            int rating = comment.getRating();
            
            // 根据评分判断是好评还是差评
            if (rating >= 4) {
                // 好评，统计好评关键词
                for (String keyword : POSITIVE_KEYWORDS) {
                    if (content.contains(keyword)) {
                        positiveKeywordCount.put(keyword, positiveKeywordCount.get(keyword) + 1);
                    }
                }
            } else if (rating <= 2) {
                // 差评，统计差评关键词
                for (String keyword : NEGATIVE_KEYWORDS) {
                    if (content.contains(keyword)) {
                        negativeKeywordCount.put(keyword, negativeKeywordCount.get(keyword) + 1);
                    }
                }
            }
        }
        
        // 提取好评关键词（出现次数大于0的关键词）
        List<Map<String, Object>> positiveKeywords = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : positiveKeywordCount.entrySet()) {
            if (entry.getValue() > 0) {
                Map<String, Object> keywordInfo = new HashMap<>();
                keywordInfo.put("keyword", entry.getKey());
                keywordInfo.put("count", entry.getValue());
                positiveKeywords.add(keywordInfo);
            }
        }
        
        // 提取差评热点（出现次数大于0的关键词）
        List<Map<String, Object>> negativeKeywords = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : negativeKeywordCount.entrySet()) {
            if (entry.getValue() > 0) {
                Map<String, Object> keywordInfo = new HashMap<>();
                keywordInfo.put("keyword", entry.getKey());
                keywordInfo.put("count", entry.getValue());
                negativeKeywords.add(keywordInfo);
            }
        }
        
        // 将分析结果放入Map
        analysisResult.put("positiveKeywords", positiveKeywords);
        analysisResult.put("negativeKeywords", negativeKeywords);
        analysisResult.put("totalComments", comments.size());
        
        return analysisResult;
    }
    
    /**
     * 提取评论中的关键词
     * @param content 评论内容
     * @param keywords 关键词列表
     * @return 提取到的关键词列表
     */
    private static List<String> extractKeywords(String content, String[] keywords) {
        List<String> extractedKeywords = new ArrayList<>();
        
        for (String keyword : keywords) {
            if (content.contains(keyword)) {
                extractedKeywords.add(keyword);
            }
        }
        
        return extractedKeywords;
    }
}