package cn.com.alibaba.web.action;

import com.opensymphony.xwork2.ActionSupport;
import java.util.List;
import cn.com.alibaba.web.model.Product;
import cn.com.alibaba.biz.impl.ProductBusinessImp;

/**
 * 商品映射调度Action
 * @author hadoop
 *
 */
public class ProductMappingDispatchAction  extends ActionSupport{
    private String keyword;
    private int categoryId;
    private double minPrice;
    private double maxPrice;
    private List<Product> productList;
    private ProductBusinessImp productBusiness = new ProductBusinessImp();

    /**
     * 显示商品首页
     */
    public void index() {

    }

    /**
     * 显示商品详情
     */
    void showDetail() {

    }

    /**
     * 搜索商品
     */
    public String searchProduct() {
        // 这里可以添加语义联想、拼写纠错等智能搜索功能
        // 目前先实现基于关键词和多维度筛选的搜索
        productList = productBusiness.searchProducts(keyword, categoryId, minPrice, maxPrice);
        return SUCCESS;
    }

    // getter和setter方法
    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public double getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(double minPrice) {
        this.minPrice = minPrice;
    }

    public double getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(double maxPrice) {
        this.maxPrice = maxPrice;
    }

    public List<Product> getProductList() {
        return productList;
    }

    public void setProductList(List<Product> productList) {
        this.productList = productList;
    }

	/**
	 * ���ӷ�����Ʒ������Ա)
	 */
	public void addProduct() {

	}
	/**
	 * �õ����е���Ʒ
	 */
	public void listAllProduct() {

	}

	/**
	 * ɾ�����¼���Ʒ
	 */
	public void deleteProductById() {

	}

	/**
	 * �����޸���Ʒ��Ϣҳ��
	 */
	public void toModifyProduct() {

	}

	/**
	 * �޸���Ʒ��Ϣ
	 */
	public void modifyProduct() {

	}
}
