package cn.com.alibaba.biz.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.com.alibaba.web.model.ProductReview;
import cn.com.alibaba.web.model.ReviewKeyword;

/**
 * 用户评价分析服务类，自动提取好评关键词与差评热点并生成可视化报告
 * @author hadoop
 *
 */
public class ReviewAnalysisService {
    
    // 模拟评价数据
    private List<ProductReview> reviewList = new ArrayList<ProductReview>();
    
    // 好评关键词库（包含权重）
    private static final Map<String, Integer> POSITIVE_WORDS = new HashMap<>();
    static {
        POSITIVE_WORDS.put("好", 1);
        POSITIVE_WORDS.put("很好", 2);
        POSITIVE_WORDS.put("非常好", 3);
        POSITIVE_WORDS.put("不错", 1);
        POSITIVE_WORDS.put("很棒", 2);
        POSITIVE_WORDS.put("优秀", 3);
        POSITIVE_WORDS.put("满意", 2);
        POSITIVE_WORDS.put("喜欢", 2);
        POSITIVE_WORDS.put("推荐", 3);
        POSITIVE_WORDS.put("质量好", 3);
        POSITIVE_WORDS.put("性价比高", 3);
        POSITIVE_WORDS.put("服务好", 2);
        POSITIVE_WORDS.put("包装好", 2);
        POSITIVE_WORDS.put("速度快", 2);
        POSITIVE_WORDS.put("内容丰富", 3);
        POSITIVE_WORDS.put("印刷精美", 2);
        POSITIVE_WORDS.put("物超所值", 3);
        POSITIVE_WORDS.put("超出预期", 3);
        POSITIVE_WORDS.put("值得购买", 3);
    }
    
    // 差评关键词库（包含权重）
    private static final Map<String, Integer> NEGATIVE_WORDS = new HashMap<>();
    static {
        NEGATIVE_WORDS.put("差", 1);
        NEGATIVE_WORDS.put("很差", 2);
        NEGATIVE_WORDS.put("非常差", 3);
        NEGATIVE_WORDS.put("不好", 1);
        NEGATIVE_WORDS.put("糟糕", 2);
        NEGATIVE_WORDS.put("失望", 2);
        NEGATIVE_WORDS.put("不满意", 2);
        NEGATIVE_WORDS.put("不喜欢", 1);
        NEGATIVE_WORDS.put("不推荐", 3);
        NEGATIVE_WORDS.put("质量差", 3);
        NEGATIVE_WORDS.put("性价比低", 3);
        NEGATIVE_WORDS.put("服务差", 2);
        NEGATIVE_WORDS.put("包装差", 2);
        NEGATIVE_WORDS.put("速度慢", 2);
        NEGATIVE_WORDS.put("内容空洞", 3);
        NEGATIVE_WORDS.put("印刷粗糙", 2);
        NEGATIVE_WORDS.put("物无所值", 3);
        NEGATIVE_WORDS.put("低于预期", 3);
        NEGATIVE_WORDS.put("不值得购买", 3);
    }
    
    public ReviewAnalysisService() {
        // 初始化模拟评价数据
        initReviewData();
    }
    
    /**
     * 初始化模拟评价数据
     */
    private void initReviewData() {
        // 商品1的评价
        reviewList.add(new ProductReview(1, "user1", 5, "这本书非常好，内容实用，值得推荐！", new Date(System.currentTimeMillis() - 3600000 * 24 * 7)));
        reviewList.add(new ProductReview(1, "user2", 4, "不错的职场小说，很有启发，质量也很好。", new Date(System.currentTimeMillis() - 3600000 * 24 * 6)));
        reviewList.add(new ProductReview(1, "user3", 3, "内容一般，印刷还可以，但价格有点贵。", new Date(System.currentTimeMillis() - 3600000 * 24 * 5)));
        reviewList.add(new ProductReview(1, "user4", 5, "非常喜欢这本书，包装精美，发货速度快！", new Date(System.currentTimeMillis() - 3600000 * 24 * 4)));
        reviewList.add(new ProductReview(1, "user5", 2, "这本书内容空洞，性价比不高，不推荐。", new Date(System.currentTimeMillis() - 3600000 * 24 * 3)));
        
        // 商品2的评价
        reviewList.add(new ProductReview(2, "user1", 5, "Java编程思想是一本经典好书，内容深入，推荐！", new Date(System.currentTimeMillis() - 3600000 * 24 * 7)));
        reviewList.add(new ProductReview(2, "user6", 4, "不错的Java书籍，适合有一定基础的开发者。", new Date(System.currentTimeMillis() - 3600000 * 24 * 6)));
        reviewList.add(new ProductReview(2, "user7", 5, "质量很好，印刷精美，是学习Java的必备书籍。", new Date(System.currentTimeMillis() - 3600000 * 24 * 5)));
        reviewList.add(new ProductReview(2, "user8", 3, "内容有点难，不太适合初学者，价格也偏高。", new Date(System.currentTimeMillis() - 3600000 * 24 * 4)));
        reviewList.add(new ProductReview(2, "user9", 5, "非常满意，包装好，发货快，值得购买！", new Date(System.currentTimeMillis() - 3600000 * 24 * 3)));
        
        // 商品3的评价
        reviewList.add(new ProductReview(3, "user10", 5, "人类简史是一本很棒的书，内容丰富，开阔眼界！", new Date(System.currentTimeMillis() - 3600000 * 24 * 7)));
        reviewList.add(new ProductReview(3, "user11", 4, "不错的历史书籍，很有启发性，值得一读。", new Date(System.currentTimeMillis() - 3600000 * 24 * 6)));
        reviewList.add(new ProductReview(3, "user12", 5, "质量好，印刷精美，包装也不错。", new Date(System.currentTimeMillis() - 3600000 * 24 * 5)));
        reviewList.add(new ProductReview(3, "user13", 2, "内容枯燥，不太容易读下去，失望。", new Date(System.currentTimeMillis() - 3600000 * 24 * 4)));
        reviewList.add(new ProductReview(3, "user14", 4, "发货速度快，服务好，整体满意。", new Date(System.currentTimeMillis() - 3600000 * 24 * 3)));
    }
    
    /**
     * 分析指定商品的用户评价
     * @param productId 商品ID
     * @return 评价分析结果
     */
    public Map<String, Object> analyzeProductReviews(int productId) {
        Map<String, Object> analysisResult = new HashMap<String, Object>();
        
        // 获取该商品的所有评价
        List<ProductReview> productReviews = getReviewsByProductId(productId);
        
        if (productReviews.isEmpty()) {
            analysisResult.put("success", false);
            analysisResult.put("message", "该商品暂无评价");
            return analysisResult;
        }
        
        // 计算总体评分
        double averageRating = calculateAverageRating(productReviews);
        
        // 计算评分分布
        Map<Integer, Integer> ratingDistribution = calculateRatingDistribution(productReviews);
        
        // 提取好评关键词
        List<ReviewKeyword> positiveKeywords = extractPositiveKeywords(productReviews);
        
        // 提取差评关键词
        List<ReviewKeyword> negativeKeywords = extractNegativeKeywords(productReviews);
        
        // 分析评价趋势
        Map<String, Double> ratingTrend = analyzeRatingTrend(productReviews);
        
        // 生成可视化报告数据
        Map<String, Object> visualizationData = generateVisualizationData(
            averageRating, ratingDistribution, positiveKeywords, negativeKeywords, ratingTrend);
        
        // 构建结果
        analysisResult.put("success", true);
        analysisResult.put("productId", productId);
        analysisResult.put("reviewCount", productReviews.size());
        analysisResult.put("averageRating", averageRating);
        analysisResult.put("ratingDistribution", ratingDistribution);
        analysisResult.put("positiveKeywords", positiveKeywords);
        analysisResult.put("negativeKeywords", negativeKeywords);
        analysisResult.put("ratingTrend", ratingTrend);
        analysisResult.put("visualizationData", visualizationData);
        
        return analysisResult;
    }
    
    /**
     * 根据商品ID获取评价列表
     * @param productId 商品ID
     * @return 评价列表
     */
    private List<ProductReview> getReviewsByProductId(int productId) {
        List<ProductReview> result = new ArrayList<ProductReview>();
        
        for (ProductReview review : reviewList) {
            if (review.getProduct_id() == productId && review.getStatus() == 1) {
                result.add(review);
            }
        }
        
        return result;
    }
    
    /**
     * 计算平均评分
     * @param reviews 评价列表
     * @return 平均评分
     */
    private double calculateAverageRating(List<ProductReview> reviews) {
        if (reviews.isEmpty()) {
            return 0.0;
        }
        
        int totalRating = 0;
        for (ProductReview review : reviews) {
            totalRating += review.getRating();
        }
        
        return Math.round(((double) totalRating / reviews.size()) * 10) / 10.0;
    }
    
    /**
     * 提取好评关键词
     * @param reviews 评价列表
     * @return 好评关键词列表
     */
    private List<ReviewKeyword> extractPositiveKeywords(List<ProductReview> reviews) {
        Map<String, ReviewKeyword> keywordMap = new HashMap<String, ReviewKeyword>();
        
        for (ProductReview review : reviews) {
            // 只分析4星及以上的评价
            if (review.getRating() >= 4) {
                String content = review.getReview_content();
                
                // 匹配好评关键词
                for (Map.Entry<String, Integer> entry : POSITIVE_WORDS.entrySet()) {
                    String positiveWord = entry.getKey();
                    int weight = entry.getValue();
                    
                    Pattern pattern = Pattern.compile(positiveWord);
                    Matcher matcher = pattern.matcher(content);
                    
                    while (matcher.find()) {
                        if (keywordMap.containsKey(positiveWord)) {
                            keywordMap.get(positiveWord).incrementCount(weight);
                        } else {
                            ReviewKeyword keyword = new ReviewKeyword(
                                review.getProduct_id(), positiveWord, 1);
                            keyword.setWeight(weight);
                            keywordMap.put(positiveWord, keyword);
                        }
                    }
                }
            }
        }
        
        // 按关键词出现次数排序
        List<ReviewKeyword> sortedKeywords = new ArrayList<ReviewKeyword>(keywordMap.values());
        Collections.sort(sortedKeywords, new Comparator<ReviewKeyword>() {
            @Override
            public int compare(ReviewKeyword o1, ReviewKeyword o2) {
                return o2.getCount() - o1.getCount();
            }
        });
        
        // 只返回前10个关键词
        return sortedKeywords.subList(0, Math.min(10, sortedKeywords.size()));
    }
    
    /**
     * 提取差评关键词
     * @param reviews 评价列表
     * @return 差评关键词列表
     */
    private List<ReviewKeyword> extractNegativeKeywords(List<ProductReview> reviews) {
        Map<String, ReviewKeyword> keywordMap = new HashMap<String, ReviewKeyword>();
        
        for (ProductReview review : reviews) {
            // 只分析2星及以下的评价
            if (review.getRating() <= 2) {
                String content = review.getReview_content();
                
                // 匹配差评关键词
                for (Map.Entry<String, Integer> entry : NEGATIVE_WORDS.entrySet()) {
                    String negativeWord = entry.getKey();
                    int weight = entry.getValue();
                    
                    Pattern pattern = Pattern.compile(negativeWord);
                    Matcher matcher = pattern.matcher(content);
                    
                    while (matcher.find()) {
                        if (keywordMap.containsKey(negativeWord)) {
                            keywordMap.get(negativeWord).incrementCount(weight);
                        } else {
                            ReviewKeyword keyword = new ReviewKeyword(
                                review.getProduct_id(), negativeWord, 0);
                            keyword.setWeight(weight);
                            keywordMap.put(negativeWord, keyword);
                        }
                    }
                }
            }
        }
        
        // 按关键词出现次数排序
        List<ReviewKeyword> sortedKeywords = new ArrayList<ReviewKeyword>(keywordMap.values());
        Collections.sort(sortedKeywords, new Comparator<ReviewKeyword>() {
            @Override
            public int compare(ReviewKeyword o1, ReviewKeyword o2) {
                return o2.getCount() - o1.getCount();
            }
        });
        
        // 只返回前10个关键词
        return sortedKeywords.subList(0, Math.min(10, sortedKeywords.size()));
    }
    
    /**
     * 计算评分分布
     * @param reviews 评价列表
     * @return 评分分布（键：评分，值：数量）
     */
    private Map<Integer, Integer> calculateRatingDistribution(List<ProductReview> reviews) {
        Map<Integer, Integer> distribution = new HashMap<Integer, Integer>();
        
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, 0);
        }
        
        for (ProductReview review : reviews) {
            int rating = review.getRating();
            distribution.put(rating, distribution.get(rating) + 1);
        }
        
        return distribution;
    }
    
    /**
     * 分析评价趋势
     * @param reviews 评价列表
     * @return 评价趋势（键：日期，值：平均评分）
     */
    private Map<String, Double> analyzeRatingTrend(List<ProductReview> reviews) {
        Map<String, Double> trend = new HashMap<String, Double>();
        Map<String, List<Integer>> dailyRatings = new HashMap<String, List<Integer>>();
        
        // 按日期分组评价
        for (ProductReview review : reviews) {
            Date reviewDate = review.getReview_date();
            // 简化日期格式为YYYY-MM-DD
            String dateStr = new java.text.SimpleDateFormat("yyyy-MM-dd").format(reviewDate);
            
            if (!dailyRatings.containsKey(dateStr)) {
                dailyRatings.put(dateStr, new ArrayList<Integer>());
            }
            dailyRatings.get(dateStr).add(review.getRating());
        }
        
        // 计算每日平均评分
        for (Map.Entry<String, List<Integer>> entry : dailyRatings.entrySet()) {
            String dateStr = entry.getKey();
            List<Integer> ratings = entry.getValue();
            
            double average = 0.0;
            for (int rating : ratings) {
                average += rating;
            }
            average /= ratings.size();
            average = Math.round(average * 10) / 10.0;
            
            trend.put(dateStr, average);
        }
        
        return trend;
    }
    
    /**
     * 生成可视化报告数据
     * @param averageRating 平均评分
     * @param ratingDistribution 评分分布
     * @param positiveKeywords 好评关键词
     * @param negativeKeywords 差评关键词
     * @param ratingTrend 评价趋势
     * @return 可视化数据
     */
    private Map<String, Object> generateVisualizationData(double averageRating, 
            Map<Integer, Integer> ratingDistribution, List<ReviewKeyword> positiveKeywords, 
            List<ReviewKeyword> negativeKeywords, Map<String, Double> ratingTrend) {
        
        Map<String, Object> visualizationData = new HashMap<String, Object>();
        
        // 评分分布数据（转换为百分比）
        Map<String, Integer> ratingDistributionPercent = new HashMap<String, Integer>();
        int totalReviews = 0;
        for (int count : ratingDistribution.values()) {
            totalReviews += count;
        }
        
        for (Map.Entry<Integer, Integer> entry : ratingDistribution.entrySet()) {
            int rating = entry.getKey();
            int count = entry.getValue();
            int percent = totalReviews > 0 ? (int) Math.round((double) count / totalReviews * 100) : 0;
            ratingDistributionPercent.put(rating + "星", percent);
        }
        
        visualizationData.put("ratingDistribution", ratingDistributionPercent);
        
        // 好评关键词云数据（按权重调整大小）
        Map<String, Integer> positiveWordCloud = new HashMap<String, Integer>();
        for (ReviewKeyword keyword : positiveKeywords) {
            // 权重越高，关键词显示越大
            int size = keyword.getCount() * keyword.getWeight();
            positiveWordCloud.put(keyword.getKeyword(), size);
        }
        
        visualizationData.put("positiveWordCloud", positiveWordCloud);
        
        // 差评关键词云数据（按权重调整大小）
        Map<String, Integer> negativeWordCloud = new HashMap<String, Integer>();
        for (ReviewKeyword keyword : negativeKeywords) {
            // 权重越高，关键词显示越大
            int size = keyword.getCount() * keyword.getWeight();
            negativeWordCloud.put(keyword.getKeyword(), size);
        }
        
        visualizationData.put("negativeWordCloud", negativeWordCloud);
        
        // 评价趋势数据
        visualizationData.put("ratingTrend", ratingTrend);
        
        // 总体评分数据
        Map<String, Object> overallRating = new HashMap<String, Object>();
        overallRating.put("average", averageRating);
        overallRating.put("totalReviews", totalReviews);
        overallRating.put("starRating", (int) Math.round(averageRating));
        
        visualizationData.put("overallRating", overallRating);
        
        return visualizationData;
    }
    
    /**
     * 添加新的评价
     * @param review 评价对象
     */
    public void addReview(ProductReview review) {
        reviewList.add(review);
    }
    
    /**
     * 获取所有评价
     * @return 评价列表
     */
    public List<ProductReview> getAllReviews() {
        return reviewList;
    }
}