package cn.com.alibaba.biz.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import cn.com.alibaba.web.model.Product;

/**
 * SearchBusinessImpl 搜索业务逻辑实现类
 * @author hadoop
 *
 */
public class SearchBusinessImpl {
    // 模拟商品数据
    private List<Product> mockProducts = new ArrayList<>();
    
    // 模拟热门搜索词
    private List<String> mockHotKeywords = new ArrayList<>();
    
    // 模拟搜索联想词
    private List<String> mockSuggestions = new ArrayList<>();
    
    public SearchBusinessImpl() {
        // 初始化模拟商品数据
        initMockProducts();
        
        // 初始化模拟热门搜索词
        initMockHotKeywords();
        
        // 初始化模拟搜索联想词
        initMockSuggestions();
    }
    
    /**
     * 初始化模拟商品数据
     */
    private void initMockProducts() {
        Product product1 = new Product();
        product1.setProduct_id(1);
        product1.setName("杜拉拉 2 华年似水(《杜拉拉升职记》第二部：超越职场的华年似水)");
        product1.setBasePrice(28.50);
        product1.setCategory_id(5);
        product1.setStandard("平装");
        product1.setPublish("陕西师范大学出版社");
        product1.setStock(283);
        product1.setImages("images/product/zb_20232215_m.jpg");
        product1.setIntro("希望这本虚构的小说，能够对人们的生活有一些超越职场规则的现实意义");
        product1.setUrl("");
        
        Product product2 = new Product();
        product2.setProduct_id(2);
        product2.setName("乔布斯传");
        product2.setBasePrice(68.00);
        product2.setCategory_id(3);
        product2.setStandard("精装");
        product2.setPublish("中信出版社");
        product2.setStock(156);
        product2.setImages("images/product/jobs.jpg");
        product2.setIntro("史蒂夫·乔布斯唯一授权传记，全面揭示乔布斯的成长经历、创业历程和管理智慧");
        product2.setUrl("");
        
        Product product3 = new Product();
        product3.setProduct_id(3);
        product3.setName("百年孤独");
        product3.setBasePrice(39.50);
        product3.setCategory_id(1);
        product3.setStandard("平装");
        product3.setPublish("南海出版公司");
        product3.setStock(421);
        product3.setImages("images/product/onehundred.jpg");
        product3.setIntro("加西亚·马尔克斯代表作，魔幻现实主义文学的巅峰之作");
        product3.setUrl("");
        
        Product product4 = new Product();
        product4.setProduct_id(4);
        product4.setName("小王子");
        product4.setBasePrice(22.00);
        product4.setCategory_id(1);
        product4.setStandard("平装");
        product4.setPublish("人民文学出版社");
        product4.setStock(678);
        product4.setImages("images/product/littleprince.jpg");
        product4.setIntro("世界经典童话，关于爱与责任的哲理故事");
        product4.setUrl("");
        
        Product product5 = new Product();
        product5.setProduct_id(5);
        product5.setName("从0到1");
        product5.setBasePrice(45.00);
        product5.setCategory_id(3);
        product5.setStandard("精装");
        product5.setPublish("中信出版社");
        product5.setStock(234);
        product5.setImages("images/product/zeroToOne.jpg");
        product5.setIntro("彼得·蒂尔代表作，开启商业与未来的秘密");
        product5.setUrl("");
        
        mockProducts.add(product1);
        mockProducts.add(product2);
        mockProducts.add(product3);
        mockProducts.add(product4);
        mockProducts.add(product5);
    }
    
    /**
     * 初始化模拟热门搜索词
     */
    private void initMockHotKeywords() {
        mockHotKeywords.add("杜拉拉");
        mockHotKeywords.add("乔布斯传");
        mockHotKeywords.add("百年孤独");
        mockHotKeywords.add("小王子");
        mockHotKeywords.add("从0到1");
        mockHotKeywords.add("职场小说");
        mockHotKeywords.add("商业传记");
        mockHotKeywords.add("经典文学");
    }
    
    /**
     * 初始化模拟搜索联想词
     */
    private void initMockSuggestions() {
        mockSuggestions.add("杜拉拉");
        mockSuggestions.add("杜拉拉升职记");
        mockSuggestions.add("杜拉拉2华年似水");
        mockSuggestions.add("乔布斯传");
        mockSuggestions.add("史蒂夫乔布斯传");
        mockSuggestions.add("百年孤独");
        mockSuggestions.add("加西亚马尔克斯");
        mockSuggestions.add("小王子");
        mockSuggestions.add("从0到1");
        mockSuggestions.add("彼得蒂尔");
    }

    /**
     * 全文搜索商品
     * @param keyword 搜索关键词
     * @return 商品列表
     */
    public List<Product> fullTextSearch(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return new ArrayList<>();
        }
        
        String lowerKeyword = keyword.toLowerCase();
        return mockProducts.stream()
                .filter(product -> product.getName().toLowerCase().contains(lowerKeyword) ||
                        product.getIntro().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    /**
     * 带筛选条件的搜索
     * @param keyword 搜索关键词
     * @param categoryId 分类ID
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param sortBy 排序方式（价格、销量、评分等）
     * @return 商品列表
     */
    public List<Product> searchWithFilters(String keyword, int categoryId, double minPrice, double maxPrice, String sortBy) {
        List<Product> result = fullTextSearch(keyword);
        
        // 分类筛选
        if (categoryId > 0) {
            result = result.stream()
                    .filter(product -> product.getCategory_id() == categoryId)
                    .collect(Collectors.toList());
        }
        
        // 价格筛选
        result = result.stream()
                .filter(product -> product.getBasePrice() >= minPrice && product.getBasePrice() <= maxPrice)
                .collect(Collectors.toList());
        
        // 排序
        if (sortBy != null && !sortBy.isEmpty()) {
            switch (sortBy) {
                case "price_asc":
                    result.sort((p1, p2) -> Double.compare(p1.getBasePrice(), p2.getBasePrice()));
                    break;
                case "price_desc":
                    result.sort((p1, p2) -> Double.compare(p2.getBasePrice(), p1.getBasePrice()));
                    break;
                case "sales":
                    // 模拟销量排序，这里用库存数量反向代替
                    result.sort((p1, p2) -> Integer.compare(p2.getStock(), p1.getStock()));
                    break;
                case "rating":
                    // 模拟评分排序，这里用固定评分
                    result.sort((p1, p2) -> Double.compare(4.5, 4.2)); // 简化处理
                    break;
                default:
                    // 默认排序
                    break;
            }
        }
        
        return result;
    }

    /**
     * 获取搜索联想词
     * @param keyword 输入的关键词
     * @return 联想词列表
     */
    public List<String> getSearchSuggestions(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return new ArrayList<>();
        }
        
        String lowerKeyword = keyword.toLowerCase();
        return mockSuggestions.stream()
                .filter(suggestion -> suggestion.toLowerCase().startsWith(lowerKeyword))
                .collect(Collectors.toList());
    }

    /**
     * 拼写纠错
     * @param keyword 输入的关键词
     * @return 纠正后的关键词
     */
    public String correctSpelling(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return keyword;
        }
        
        // 简化的拼写纠错逻辑，这里只处理常见的错误
        String lowerKeyword = keyword.toLowerCase();
        
        // 模拟拼写纠错映射
        if (lowerKeyword.equals("dulala")) {
            return "杜拉拉";
        } else if (lowerKeyword.equals("qbsz")) {
            return "乔布斯传";
        } else if (lowerKeyword.equals("bngd")) {
            return "百年孤独";
        } else if (lowerKeyword.equals("xwz")) {
            return "小王子";
        } else if (lowerKeyword.equals("cong0dao1")) {
            return "从0到1";
        }
        
        // 如果没有匹配的纠错词，返回原词
        return keyword;
    }

    /**
     * 热门搜索词
     * @return 热门搜索词列表
     */
    public List<String> getHotSearchKeywords() {
        return new ArrayList<>(mockHotKeywords);
    }
}
