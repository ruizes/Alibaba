package cn.com.alibaba.dao.impl;

import java.util.List;

import cn.com.alibaba.web.model.Review;

/**
 * ReviewDAOImpl 提供用户评价的数据库操作
 * 
 * @author hadoop
 * 
 */
public class ReviewDAOImpl {
    /**
     * 根据商品ID获取所有评价
     * @param productId
     * @return
     */
    public List<Review> findReviewsByProductId(int productId) {
        List<Review> list = null;
        return list;
    }

    /**
     * 根据商品ID和评分获取评价
     * @param productId
     * @param rating
     * @return
     */
    public List<Review> findReviewsByProductIdAndRating(int productId, int rating) {
        List<Review> list = null;
        return list;
    }

    /**
     * 添加评价
     * @param review
     */
    public void save(Review review) {

    }

    /**
     * 更新评价
     * @param review
     */
    public void update(Review review) {

    }

    /**
     * 删除评价
     * @param reviewId
     */
    public void delete(int reviewId) {

    }

    /**
     * 获取所有评价
     * @return
     */
    public List<Review> findAllReviews() {
        List<Review> list = null;
        return list;
    }
}
