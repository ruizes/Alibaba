package cn.com.alibaba.biz.impl;

import java.util.List;

import cn.com.alibaba.web.model.Product;
import cn.com.alibaba.dao.impl.ProductDAOImpl;
import cn.com.alibaba.util.SearchUtil;

/**
 * ProductBusinessImpl 商品业务实现类
 * @author hadoop
 *
 */
public class ProductBusinessImp {
    private ProductDAOImpl productDAO = new ProductDAOImpl();
    
    public ProductBusinessImp(){
        
    }
    /**
     * 根据商品 ID 获取对应的商品
     */
    public Product getProductById(Long lon){
        Product product = null;
        
        return product;
    }
    /**
     * 获取所有商品
     */
    public List findAllProducts(){
        List list = null;
        
        return list;
    }
    
    /**
     * 删除商品，根据指定的商品 ID
     */
    public void deleteProductById(Long log){
        
    }
    
    /**
     * 修改商品，根据指定的商品 ID
     */
    public void modifyProduct(Product product){
        
    }
    
    /**
     * 添加商品
     */
    public void addProduct(Product product){
        
    }
    
    /**
     *  根据指定的分类 ID 得到该分类下的商品
     */
    public List findAllProductByCategoryID(Long lo){
        List list = null;
        
        return list;
    }
    
    /**
     * 搜索商品，支持关键词、分类和价格区间筛选，以及语义分析和拼写纠错
     */
    public List<Product> searchProducts(String keyword, int categoryId, double minPrice, double maxPrice){
        List<Product> list = null;
        
        try {
            // 1. 拼写纠错
            String correctedKeyword = SearchUtil.correctSpelling(keyword);
            
            // 2. 语义联想，获取相关搜索关键词
            List<String> semanticKeywords = SearchUtil.getSemanticSuggestions(correctedKeyword);
            
            // 3. 执行搜索，先使用纠错后的关键词
            list = productDAO.searchProducts(correctedKeyword, categoryId, minPrice, maxPrice);
            
            // 4. 如果没有找到结果，尝试使用语义联想的关键词
            if (list == null || list.isEmpty()) {
                for (String semanticKeyword : semanticKeywords) {
                    if (!semanticKeyword.equals(correctedKeyword)) {
                        list = productDAO.searchProducts(semanticKeyword, categoryId, minPrice, maxPrice);
                        if (list != null && !list.isEmpty()) {
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return list;
    }
}
