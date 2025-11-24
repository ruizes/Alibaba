package cn.com.alibaba.web.model;

/**
 * 评价关键词模型类
 * @author hadoop
 *
 */
public class ReviewKeyword {
    private int keyword_id;
    private int product_id;
    private String keyword;
    private int type; // 1:好评关键词, 0:差评关键词
    private int count;
    private int weight; // 关键词权重，用于排序和可视化
    
    public ReviewKeyword() {
        super();
    }
    
    public ReviewKeyword(int product_id, String keyword, int type) {
        super();
        this.product_id = product_id;
        this.keyword = keyword;
        this.type = type;
        this.count = 1;
        this.weight = 1;
    }
    
    public int getKeyword_id() {
        return keyword_id;
    }
    public void setKeyword_id(int keyword_id) {
        this.keyword_id = keyword_id;
    }
    public int getProduct_id() {
        return product_id;
    }
    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }
    public String getKeyword() {
        return keyword;
    }
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
    public int getType() {
        return type;
    }
    public void setType(int type) {
        this.type = type;
    }
    public int getCount() {
        return count;
    }
    public void setCount(int count) {
        this.count = count;
    }
    
    public int getWeight() {
        return weight;
    }
    public void setWeight(int weight) {
        this.weight = weight;
    }
    
    public void incrementCount() {
        this.count++;
    }
    
    public void incrementCount(int weight) {
        this.count += weight;
    }
}