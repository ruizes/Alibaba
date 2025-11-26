package cn.com.alibaba.web.model;

public class Review {
    /*
     * review_id integer auto_increment/ pk
     * product_id integer / 商品id
     * username varchar(20) / 用户名
     * rating integer not null / 评分1-5
     * content varchar(1024) not null / 评价内容
     * create_time datetime not null / 创建时间
     * helpful integer default 0 / 有用数
     */
    private int review_id;
    private int product_id;
    private String username;
    private int rating;
    private String content;
    private String create_time;
    private int helpful;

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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreate_time() {
        return create_time;
    }

    public void setCreate_time(String create_time) {
        this.create_time = create_time;
    }

    public int getHelpful() {
        return helpful;
    }

    public void setHelpful(int helpful) {
        this.helpful = helpful;
    }
}
