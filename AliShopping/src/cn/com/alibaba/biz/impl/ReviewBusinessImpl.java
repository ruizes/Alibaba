package cn.com.alibaba.biz.impl;

import java.util.List;

import cn.com.alibaba.web.model.Review;

/**
 * ReviewBusinessImpl 用户评价业务逻辑实现类
 * @author hadoop
 *
 */
public class ReviewBusinessImpl {
    public ReviewBusinessImpl() {
    }

    /**
     * 根据商品ID获取所有评价
     */
    public List<Review> getReviewsByProductId(int productId) {
        List<Review> list = null;
        return list;
    }

    /**
     * 根据商品ID获取好评（评分>=4）
     */
    public List<Review> getPositiveReviewsByProductId(int productId) {
        List<Review> list = null;
        return list;
    }

    /**
     * 根据商品ID获取差评（评分<=2）
     */
    public List<Review> getNegativeReviewsByProductId(int productId) {
        List<Review> list = null;
        return list;
    }

    /**
     * 添加评价
     */
    public void addReview(Review review) {

    }

    /**
     * 更新评价
     */
    public void modifyReview(Review review) {

    }

    /**
     * 删除评价
     */
    public void deleteReview(int reviewId) {

    }

    /**
     * 分析商品评价，提取关键词
     */
    public ReviewAnalysisResult analyzeProductReviews(int productId) {
        return null;
    }
}

/**
 * 评价分析结果类
 */
class ReviewAnalysisResult {
    private List<String> positiveKeywords; // 好评关键词
    private List<String> negativeKeywords; // 差评关键词
    private double averageRating; // 平均评分
    private int totalReviews; // 总评价数
    private int positiveCount; // 好评数
    private int negativeCount; // 差评数

    // getter和setter方法
    public List<String> getPositiveKeywords() {
        return positiveKeywords;
    }

    public void setPositiveKeywords(List<String> positiveKeywords) {
        this.positiveKeywords = positiveKeywords;
    }

    public List<String> getNegativeKeywords() {
        return negativeKeywords;
    }

    public void setNegativeKeywords(List<String> negativeKeywords) {
        this.negativeKeywords = negativeKeywords;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(int totalReviews) {
        this.totalReviews = totalReviews;
    }

    public int getPositiveCount() {
        return positiveCount;
    }

    public void setPositiveCount(int positiveCount) {
        this.positiveCount = positiveCount;
    }

    public int getNegativeCount() {
        return negativeCount;
    }

    public void setNegativeCount(int negativeCount) {
        this.negativeCount = negativeCount;
    }
}
