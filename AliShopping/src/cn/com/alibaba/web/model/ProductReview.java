package cn.com.alibaba.web.model;

import java.util.Date;

/**
 * 商品评价模型类
 * @author hadoop
 *
 */
public class ProductReview {
    private int review_id;
    private int product_id;
    private String username;
    private int rating;
    private String review_content;
    private Date review_date;
    private int helpful_count;
    private int status;
    
    public ProductReview() {
        super();
    }
    
    public ProductReview(int product_id, String username, int rating, String review_content) {
        super();
        this.product_id = product_id;
        this.username = username;
        this.rating = rating;
        this.review_content = review_content;
        this.review_date = new Date();
        this.helpful_count = 0;
        this.status = 1;
    }
    
    public int getReview_id() {
        return review_id;
    }
    public void setReview_id(int review_id) {
        this.review_id = review_id;
    }
    public int getProduct_id() {
        return product_id;
    }
    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public int getRating() {
        return rating;
    }
    public void setRating(int rating) {
        this.rating = rating;
    }
    public String getReview_content() {
        return review_content;
    }
    public void setReview_content(String review_content) {
        this.review_content = review_content;
    }
    public Date getReview_date() {
        return review_date;
    }
    public void setReview_date(Date review_date) {
        this.review_date = review_date;
    }
    public int getHelpful_count() {
        return helpful_count;
    }
    public void setHelpful_count(int helpful_count) {
        this.helpful_count = helpful_count;
    }
    public int getStatus() {
        return status;
    }
    public void setStatus(int status) {
        this.status = status;
    }
}