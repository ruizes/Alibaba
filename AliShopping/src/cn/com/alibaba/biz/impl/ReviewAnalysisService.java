package cn.com.alibaba.biz.impl;

import java.util.ArrayList;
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
    
    // 好评关键词库
    private static final String[] POSITIVE_WORDS = {
        "好", "很好", "非常好", "不错", "很棒", "优秀", "满意", "喜欢", "推荐", 
        "质量好", "性价比高", "服务好", "包装好", "速度快", "内容丰富", "印刷精美"
    };
    
    // 差评关键词库
    private static final String[] NEGATIVE_WORDS = {
        "差", "很差", "非常差", "不好", "糟糕", "失望", "不满意", "不喜欢", "不推荐",
        "质量差", "性价比低", "服务差", "包装差", "速度慢", "内容空洞", "印刷粗糙"
    };
    
    public ReviewAnalysisService() {
        // 初始化模拟评价数据
        initReviewData();
    }
    
    /**
     * 初始化模拟评价数据
     */
    private void initReviewData() {
        // 商品1的评价
        reviewList.add(new ProductReview(1, "user1", 5, "这本书非常好，内容实用，值得推荐！"));
        reviewList.add(new ProductReview(1, "user2", 4, "不错的职场小说，很有启发，质量也很好。"));
        reviewList.add(new ProductReview(1, "user3", 3, "内容一般，印刷还可以，但价格有点贵。"));
        reviewList.add(new ProductReview(1, "user4", 5, "非常喜欢这本书，包装精美，发货速度快！"));
        reviewList.add(new ProductReview(1, "user5", 2, "这本书内容空洞，性价比不高，不推荐。"));
        
        // 商品2的评价
        reviewList.add(new ProductReview(2, "user1", 5, "Java编程思想是一本经典好书，内容深入，推荐！"));
        reviewList.add(new ProductReview(2, "user6", 4, "不错的Java书籍，适合有一定基础的开发者。"));
        reviewList.add(new ProductReview(2, "user7", 5, "质量很好，印刷精美，是学习Java的必备书籍。"));
        reviewList.add(new ProductReview(2, "user8", 3, "内容有点难，不太适合初学者，价格也偏高。"));
        reviewList.add(new ProductReview(2, "user9", 5, "非常满意，包装好，发货快，值得购买！"));
        
        // 商品3的评价
        reviewList.add(new ProductReview(3, "user10", 5, "人类简史是一本很棒的书，内容丰富，开阔眼界！"));
        reviewList.add(new ProductReview(3, "user11", 4, "不错的历史书籍，很有启发性，值得一读。"));
        reviewList.add(new ProductReview(3, "user12", 5, "质量好，印刷精美，包装也不错。"));
        reviewList.add(new ProductReview(3, "user13", 2, "内容枯燥，不太容易读下去，失望。"));
        reviewList.add(new ProductReview(3, "user14", 4, "发货速度快，服务好，整体满意。"));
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
        
        // 提取好评关键词
        List<ReviewKeyword> positiveKeywords = extractPositiveKeywords(productReviews);
        
        // 提取差评关键词
        List<ReviewKeyword> negativeKeywords = extractNegativeKeywords(productReviews);
        
        // 生成可视化报告数据
        Map<String, Object> visualizationData = generateVisualizationData(
            averageRating, positiveKeywords, negativeKeywords);
        
        // 构建结果
        analysisResult.put("success", true);
        analysisResult.put("productId", productId);
        analysisResult.put("reviewCount", productReviews.size());
        analysisResult.put("averageRating", averageRating);
        analysisResult.put("positiveKeywords", positiveKeywords);
        analysisResult.put("negativeKeywords", negativeKeywords);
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
                for (String positiveWord : POSITIVE_WORDS) {
                    Pattern pattern = Pattern.compile(positiveWord);
                    Matcher matcher = pattern.matcher(content);
                    
                    while (matcher.find()) {
                        if (keywordMap.containsKey(positiveWord)) {
                            keywordMap.get(positiveWord).incrementCount();
                        } else {
                            keywordMap.put(positiveWord, new ReviewKeyword(
                                review.getProduct_id(), positiveWord, 1));
                        }
                    }
                }
            }
        }
        
        return new ArrayList<ReviewKeyword>(keywordMap.values());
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
                for (String negativeWord : NEGATIVE_WORDS) {
                    Pattern pattern = Pattern.compile(negativeWord);
                    Matcher matcher = pattern.matcher(content);
                    
                    while (matcher.find()) {
                        if (keywordMap.containsKey(negativeWord)) {
                            keywordMap.get(negativeWord).incrementCount();
                        } else {
                            keywordMap.put(negativeWord, new ReviewKeyword(
                                review.getProduct_id(), negativeWord, 0));
                        }
                    }
                }
            }
        }
        
        return new ArrayList<ReviewKeyword>(keywordMap.values());
    }
    
    /**
     * 生成可视化报告数据
     * @param averageRating 平均评分
     * @param positiveKeywords 好评关键词
     * @param negativeKeywords 差评关键词
     * @return 可视化数据
     */
    private Map<String, Object> generateVisualizationData(double averageRating, 
            List<ReviewKeyword> positiveKeywords, List<ReviewKeyword> negativeKeywords) {
        
        Map<String, Object> visualizationData = new HashMap<String, Object>();
        
        // 评分分布数据
        Map<String, Integer> ratingDistribution = new HashMap<String, Integer>();
        ratingDistribution.put("5星", (int) Math.round(averageRating * 20));
        ratingDistribution.put("4星", (int) Math.round(averageRating * 15));
        ratingDistribution.put("3星", (int) Math.round((5 - averageRating) * 10));
        ratingDistribution.put("2星", (int) Math.round((5 - averageRating) * 8));
        ratingDistribution.put("1星", (int) Math.round((5 - averageRating) * 7));
        
        visualizationData.put("ratingDistribution", ratingDistribution);
        
        // 好评关键词云数据
        Map<String, Integer> positiveWordCloud = new HashMap<String, Integer>();
        for (ReviewKeyword keyword : positiveKeywords) {
            positiveWordCloud.put(keyword.getKeyword(), keyword.getCount());
        }
        
        visualizationData.put("positiveWordCloud", positiveWordCloud);
        
        // 差评关键词云数据
        Map<String, Integer> negativeWordCloud = new HashMap<String, Integer>();
        for (ReviewKeyword keyword : negativeKeywords) {
            negativeWordCloud.put(keyword.getKeyword(), keyword.getCount());
        }
        
        visualizationData.put("negativeWordCloud", negativeWordCloud);
        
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