package cn.com.alibaba.web.action;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts2.ServletActionContext;

import com.opensymphony.xwork2.ActionSupport;

import cn.com.alibaba.biz.impl.IntelligentSearchService;
import cn.com.alibaba.biz.impl.ReviewAnalysisService;
import cn.com.alibaba.web.model.Product;
import cn.com.alibaba.web.model.ProductReview;
import cn.com.alibaba.web.model.ReviewKeyword;

/**
 * 商品管理相关的控制器
 * @author hadoop
 *
 */
public class ProductMappingDispatchAction  extends ActionSupport{
	private static final long serialVersionUID = 1L;
	private IntelligentSearchService searchService;
	private ReviewAnalysisService reviewAnalysisService;
	
	public ProductMappingDispatchAction() {
		searchService = new IntelligentSearchService();
		reviewAnalysisService = new ReviewAnalysisService();
	}
	
	/**
	 * 显示智能搜索页面
	 */
	public String toSearch() {
		return SUCCESS;
	}

	/**
	 * 智能搜索商品
	 */
	public String searchProduct() {
		HttpServletRequest request = ServletActionContext.getRequest();
		String queryString = request.getParameter("query");
		String categoryIdStr = request.getParameter("categoryId");
		String minPriceStr = request.getParameter("minPrice");
		String maxPriceStr = request.getParameter("maxPrice");
		
		int categoryId = categoryIdStr != null && !categoryIdStr.isEmpty() ? Integer.parseInt(categoryIdStr) : 0;
		double minPrice = minPriceStr != null && !minPriceStr.isEmpty() ? Double.parseDouble(minPriceStr) : -1;
		double maxPrice = maxPriceStr != null && !maxPriceStr.isEmpty() ? Double.parseDouble(maxPriceStr) : -1;
		
		List<Product> searchResults = searchService.intelligentSearch(queryString, categoryId, minPrice, maxPrice);
		
		request.setAttribute("searchResults", searchResults);
		request.setAttribute("query", queryString);
		request.setAttribute("categoryId", categoryId);
		request.setAttribute("minPrice", minPrice);
		request.setAttribute("maxPrice", maxPrice);
		
		return SUCCESS;
	}

	/**
	 * 显示商品评价分析页面
	 */
	public String toReviewAnalysis() {
		HttpServletRequest request = ServletActionContext.getRequest();
		String productIdStr = request.getParameter("productId");
		
		if (productIdStr != null && !productIdStr.isEmpty()) {
			int productId = Integer.parseInt(productIdStr);
			Map<String, Object> analysisResult = reviewAnalysisService.analyzeProductReviews(productId);
			
			request.setAttribute("analysisResult", analysisResult);
			request.setAttribute("productId", productId);
		}
		
		return SUCCESS;
	}

	/**
	 * 获取所有商品
	 */
	public String listAllProduct() {
		List<Product> productList = searchService.getAllProducts();
		HttpServletRequest request = ServletActionContext.getRequest();
		request.setAttribute("productList", productList);
		return SUCCESS;
	}
	
	/**
	 * 显示商品详情
	 */
	public String showDetail() {
		HttpServletRequest request = ServletActionContext.getRequest();
		String productIdStr = request.getParameter("productId");
		
		if (productIdStr != null && !productIdStr.isEmpty()) {
			int productId = Integer.parseInt(productIdStr);
			// 这里可以添加获取商品详情的逻辑
			request.setAttribute("productId", productId);
		}
		
		return SUCCESS;
	}
	
	// 其他方法保持不变...
	
	/**
	 * 显示我的 GWAP 首页
	 */
	public void index() {

	}

	/**
	 * 添加新商品(管理员)
	 */
	public void addProduct() {

	}

	/**
	 * 删除指定编号的商品
	 */
	public void deleteProductById() {

	}

	/**
	 * 转到修改商品信息页面
	 */
	public void toModifyProduct() {

	}

	/**
	 * 修改商品信息
	 */
	public void modifyProduct() {

	}
}
