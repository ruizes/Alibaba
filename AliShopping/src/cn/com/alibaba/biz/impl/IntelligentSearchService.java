package cn.com.alibaba.biz.impl;

import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.search.highlight.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.RAMDirectory;
import org.apache.lucene.util.Version;

import java.io.IOException;
import java.util.*;
import cn.com.alibaba.web.model.Product;

/**
 * 智能搜索服务实现类，提供基于商品内容的智能搜索功能
 * 支持语义联想、拼写纠错及多维度筛选
 * @author hadoop
 *
 */
public class IntelligentSearchService {
    private Directory directory = new RAMDirectory();
    private Analyzer analyzer = new StandardAnalyzer(Version.LUCENE_47);
    private IndexWriterConfig config = new IndexWriterConfig(Version.LUCENE_47, analyzer);
    
    // 模拟商品数据
    private List<Product> mockProducts = new ArrayList<>();
    
    public IntelligentSearchService() throws IOException {
        // 初始化模拟商品数据
        mockProducts.add(new Product(1, "iPhone 14 Pro", 6999.00, 1, 100, "iphone14.jpg", "最新款苹果手机，搭载A16芯片，支持灵动岛功能，拍照效果出色，续航能力强"));
        mockProducts.add(new Product(2, "华为Mate 50 Pro", 5999.00, 1, 80, "mate50.jpg", "华为旗舰手机，支持卫星通信，拍照效果出色，续航能力强，系统流畅"));
        mockProducts.add(new Product(3, "小米13 Ultra", 4999.00, 1, 120, "mi13.jpg", "小米高端旗舰，徕卡影像，性能强劲，拍照效果优秀，屏幕素质高"));
        mockProducts.add(new Product(4, "OPPO Find X6 Pro", 5999.00, 1, 90, "findx6.jpg", "OPPO影像旗舰，哈苏认证，拍照体验优秀，续航能力强，系统流畅"));
        mockProducts.add(new Product(5, "vivo X90 Pro+", 6499.00, 1, 70, "x90.jpg", "vivo影像旗舰，蔡司认证，拍照效果顶级，屏幕素质高，性能强劲"));
        mockProducts.add(new Product(6, "MacBook Pro 14", 14999.00, 2, 50, "macbook.jpg", "苹果笔记本电脑，M2 Pro芯片，性能强劲，屏幕素质高，续航能力强"));
        mockProducts.add(new Product(7, "联想拯救者Y9000P", 9999.00, 2, 60, "lenovo.jpg", "游戏笔记本电脑，RTX 4070显卡，性能出色，散热效果好，屏幕素质高"));
        mockProducts.add(new Product(8, "戴尔灵越16 Plus", 7999.00, 2, 40, "dell.jpg", "创作笔记本电脑，高色域屏幕，性能优秀，续航能力强，外观设计精美"));
        mockProducts.add(new Product(9, "华硕ROG幻16", 12999.00, 2, 30, "rog.jpg", "高端游戏笔记本，RTX 4080显卡，性能顶级，散热效果好，屏幕素质高"));
        mockProducts.add(new Product(10, "惠普暗影精灵9", 8999.00, 2, 50, "hp.jpg", "游戏笔记本电脑，RTX 4060显卡，性价比高，性能出色，散热效果好"));
        mockProducts.add(new Product(11, "iPad Air 5", 4599.00, 3, 70, "ipadair.jpg", "苹果平板电脑，M1芯片，性能强劲，屏幕素质高，续航能力强"));
        mockProducts.add(new Product(12, "华为MatePad Pro 11", 3999.00, 3, 60, "matepad.jpg", "华为平板电脑，鸿蒙系统，性能出色，屏幕素质高，支持多屏协同"));
        mockProducts.add(new Product(13, "小米平板6 Pro", 2999.00, 3, 80, "mipad.jpg", "小米平板电脑，骁龙8+芯片，性能强劲，屏幕素质高，性价比高"));
        mockProducts.add(new Product(14, "三星Galaxy Tab S9", 6999.00, 3, 50, "samsungtab.jpg", "三星平板电脑，骁龙8 Gen 2芯片，性能顶级，屏幕素质高，支持S Pen"));
        mockProducts.add(new Product(15, "微软Surface Pro 9", 8999.00, 3, 40, "surface.jpg", "微软平板电脑，第12代酷睿芯片，性能出色，屏幕素质高，支持触控笔"));
        
        // 初始化索引
        initializeIndex();
    }
    
    // 初始化索引
    private void initializeIndex() throws IOException {
        IndexWriter writer = new IndexWriter(directory, config);
        for (Product product : mockProducts) {
            Document doc = new Document();
            doc.add(new StringField("productId", String.valueOf(product.getProductId()), Field.Store.YES));
            doc.add(new TextField("name", product.getName(), Field.Store.YES));
            doc.add(new TextField("intro", product.getIntro(), Field.Store.YES));
            doc.add(new StringField("categoryId", String.valueOf(product.getCategoryId()), Field.Store.YES));
            doc.add(new StringField("basePrice", String.valueOf(product.getBasePrice()), Field.Store.YES));
            writer.addDocument(doc);
        }
        writer.close();
    }
    
    // 智能搜索方法
    public List<Product> intelligentSearch(String queryString, Integer categoryId, Double minPrice, Double maxPrice) throws IOException, ParseException {
        // 拼写纠错
        String correctedQuery = spellCorrection(queryString);
        
        // 语义联想
        List<String> suggestions = semanticSuggestions(correctedQuery);
        
        // 创建查询
        IndexReader reader = DirectoryReader.open(directory);
        IndexSearcher searcher = new IndexSearcher(reader);
        
        // 多字段查询
        String[] fields = {"name", "intro"};
        MultiFieldQueryParser parser = new MultiFieldQueryParser(Version.LUCENE_47, fields, analyzer);
        Query query = parser.parse(correctedQuery);
        
        // 添加分类筛选
        if (categoryId != null && categoryId > 0) {
            Query categoryQuery = new TermQuery(new Term("categoryId", String.valueOf(categoryId)));
            query = new BooleanQuery().add(query, BooleanClause.Occur.MUST).add(categoryQuery, BooleanClause.Occur.MUST);
        }
        
        // 添加价格范围筛选
        if (minPrice != null || maxPrice != null) {
            NumericRangeQuery<Double> priceQuery = NumericRangeQuery.newDoubleRange("basePrice", minPrice, maxPrice, true, true);
            query = new BooleanQuery().add(query, BooleanClause.Occur.MUST).add(priceQuery, BooleanClause.Occur.MUST);
        }
        
        // 执行查询
        TopDocs topDocs = searcher.search(query, 100);
        ScoreDoc[] scoreDocs = topDocs.scoreDocs;
        
        // 高亮显示
        Highlighter highlighter = new Highlighter(new SimpleHTMLFormatter("<span class='highlight'>", "</span>"), new QueryScorer(query));
        
        List<Product> results = new ArrayList<>();
        for (ScoreDoc scoreDoc : scoreDocs) {
            Document doc = searcher.doc(scoreDoc.doc);
            Product product = new Product();
            product.setProductId(Integer.parseInt(doc.get("productId")));
            product.setName(doc.get("name"));
            product.setIntro(doc.get("intro"));
            product.setCategoryId(Integer.parseInt(doc.get("categoryId")));
            product.setBasePrice(Double.parseDouble(doc.get("basePrice")));
            
            // 高亮处理
            try {
                TokenStream tokenStream = analyzer.tokenStream("name", new StringReader(product.getName()));
                String highlightedName = highlighter.getBestFragment(tokenStream, product.getName());
                if (highlightedName != null) {
                    product.setName(highlightedName);
                }
                
                tokenStream = analyzer.tokenStream("intro", new StringReader(product.getIntro()));
                String highlightedIntro = highlighter.getBestFragment(tokenStream, product.getIntro());
                if (highlightedIntro != null) {
                    product.setIntro(highlightedIntro);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            results.add(product);
        }
        
        reader.close();
        return results;
    }
    
    // 拼写纠错方法 - 增强版
    private String spellCorrection(String query) {
        // 常见拼写错误映射表
        Map<String, String> corrections = new HashMap<>();
        corrections.put("iphon", "iphone");
        corrections.put("iphonex", "iphone x");
        corrections.put("iphone14pro", "iphone 14 pro");
        corrections.put("huawe", "华为");
        corrections.put("huaweimate", "华为mate");
        corrections.put("xiaom", "小米");
        corrections.put("xiaomimi", "小米 mi");
        corrections.put("macbok", "macbook");
        corrections.put("macbookpro", "macbook pro");
        corrections.put("laptop", "笔记本电脑");
        corrections.put("notebook", "笔记本电脑");
        corrections.put("phone", "手机");
        corrections.put("mobile", "手机");
        corrections.put("pad", "平板");
        corrections.put("tablet", "平板");
        corrections.put("game", "游戏");
        corrections.put("gaming", "游戏");
        corrections.put("performance", "性能");
        corrections.put("speed", "性能");
        corrections.put("camera", "拍照");
        corrections.put("photo", "拍照");
        corrections.put("battery", "续航");
        corrections.put("batterylife", "续航");
        corrections.put("screen", "屏幕");
        corrections.put("display", "屏幕");
        corrections.put("chip", "芯片");
        corrections.put("processor", "芯片");
        corrections.put("gpu", "显卡");
        corrections.put("graphic", "显卡");
        corrections.put("java编程思想4", "Java编程思想（第4版）");
        corrections.put("java编程思想", "Java编程思想（第4版）");
        
        String[] words = query.split("\\s+");
        StringBuilder corrected = new StringBuilder();
        for (String word : words) {
            String lowerWord = word.toLowerCase();
            
            // 首先尝试精确匹配
            if (corrections.containsKey(lowerWord)) {
                corrected.append(corrections.get(lowerWord)).append(" ");
            }
            // 其次尝试模糊匹配（编辑距离为1或2）
            else {
                String bestMatch = findBestFuzzyMatch(lowerWord, corrections.keySet());
                if (bestMatch != null) {
                    corrected.append(corrections.get(bestMatch)).append(" ");
                }
                // 最后保留原词
                else {
                    corrected.append(word).append(" ");
                }
            }
        }
        return corrected.toString().trim();
    }
    
    // 模糊匹配辅助方法（计算编辑距离）
    private String findBestFuzzyMatch(String word, Set<String> candidates) {
        String bestMatch = null;
        int minDistance = Integer.MAX_VALUE;
        
        for (String candidate : candidates) {
            int distance = calculateLevenshteinDistance(word, candidate);
            // 只考虑编辑距离小于等于2的匹配
            if (distance <= 2 && distance < minDistance) {
                minDistance = distance;
                bestMatch = candidate;
            }
        }
        
        return bestMatch;
    }
    
    // 计算Levenshtein编辑距离
    private int calculateLevenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];
        
        for (int i = 0; i <= s1.length(); i++) {
            dp[i][0] = i;
        }
        
        for (int j = 0; j <= s2.length(); j++) {
            dp[0][j] = j;
        }
        
        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                int cost = s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
            }
        }
        
        return dp[s1.length()][s2.length()];
    }
    
    // 语义联想方法 - 增强版
    private List<String> semanticSuggestions(String query) {
        // 从商品数据中动态提取关键词和联想词
        Map<String, Set<String>> brandMap = new HashMap<>(); // 品牌 -> 相关商品/分类
        Map<String, Set<String>> categoryMap = new HashMap<>(); // 分类 -> 相关商品/品牌/特征
        Map<String, Set<String>> featureMap = new HashMap<>(); // 特征 -> 相关商品/分类/品牌
        Map<String, Set<String>> productMap = new HashMap<>(); // 商品 -> 相关品牌/分类/特征
        
        // 预定义分类映射
        Map<Integer, String> categoryNames = new HashMap<>();
        categoryNames.put(1, "手机");
        categoryNames.put(2, "笔记本电脑");
        categoryNames.put(3, "平板");
        
        // 预定义品牌、分类、特征关键词库
        Set<String> brands = new HashSet<>(Arrays.asList("iphone", "苹果", "华为", "小米", "oppo", "vivo", "macbook", "联想", "戴尔", "华硕", "惠普", "三星", "微软"));
        Set<String> categories = new HashSet<>(Arrays.asList("手机", "笔记本电脑", "平板"));
        Set<String> features = new HashSet<>(Arrays.asList("拍照", "续航", "性能", "屏幕", "芯片", "显卡", "游戏", "轻薄", "创作", "办公", "鸿蒙", "徕卡", "哈苏", "蔡司", "快充", "高分辨率", "oled", "高刷新率"));
        
        // 从商品数据中提取关键词并建立关联
        for (Product product : mockProducts) {
            String productName = product.getName().toLowerCase();
            String productIntro = product.getIntro().toLowerCase();
            String categoryName = categoryNames.get(product.getCategoryId());
            
            // 提取商品所属的品牌
            Set<String> productBrands = new HashSet<>();
            for (String brand : brands) {
                if (productName.contains(brand) || productIntro.contains(brand)) {
                    productBrands.add(brand);
                    // 建立品牌与商品、分类的关联
                    brandMap.computeIfAbsent(brand, k -> new HashSet<>()).add(productName);
                    brandMap.computeIfAbsent(brand, k -> new HashSet<>()).add(categoryName);
                }
            }
            
            // 建立分类与商品、品牌、特征的关联
            categoryMap.computeIfAbsent(categoryName, k -> new HashSet<>()).add(productName);
            categoryMap.computeIfAbsent(categoryName, k -> new HashSet<>()).addAll(productBrands);
            
            // 提取商品的特征
            Set<String> productFeatures = new HashSet<>();
            for (String feature : features) {
                if (productIntro.contains(feature)) {
                    productFeatures.add(feature);
                    // 建立特征与商品、分类、品牌的关联
                    featureMap.computeIfAbsent(feature, k -> new HashSet<>()).add(productName);
                    featureMap.computeIfAbsent(feature, k -> new HashSet<>()).add(categoryName);
                    featureMap.computeIfAbsent(feature, k -> new HashSet<>()).addAll(productBrands);
                    // 建立分类与特征的关联
                    categoryMap.computeIfAbsent(categoryName, k -> new HashSet<>()).add(feature);
                }
            }
            
            // 建立商品与品牌、分类、特征的关联
            productMap.computeIfAbsent(productName, k -> new HashSet<>()).addAll(productBrands);
            productMap.computeIfAbsent(productName, k -> new HashSet<>()).add(categoryName);
            productMap.computeIfAbsent(productName, k -> new HashSet<>()).addAll(productFeatures);
        }
        
        List<String> suggestions = new ArrayList<>();
        String[] queryWords = query.split("\\s+");
        
        // 分析查询词类型并生成联想
        for (String word : queryWords) {
            String lowerWord = word.toLowerCase();
            
            // 1. 如果是品牌词
            if (brands.contains(lowerWord)) {
                // 添加相关商品
                if (brandMap.containsKey(lowerWord)) {
                    suggestions.addAll(brandMap.get(lowerWord));
                }
                // 添加相关分类
                suggestions.addAll(categories);
                // 添加该品牌常见的特征
                suggestions.addAll(Arrays.asList("拍照", "续航", "性能", "屏幕"));
            }
            // 2. 如果是分类词
            else if (categories.contains(lowerWord)) {
                // 添加相关品牌
                suggestions.addAll(brands);
                // 添加相关商品
                if (categoryMap.containsKey(lowerWord)) {
                    suggestions.addAll(categoryMap.get(lowerWord));
                }
                // 添加该分类常见的特征
                if (lowerWord.equals("手机")) {
                    suggestions.addAll(Arrays.asList("拍照", "续航", "性能", "屏幕", "鸿蒙", "徕卡", "哈苏", "蔡司", "快充"));
                } else if (lowerWord.equals("笔记本电脑")) {
                    suggestions.addAll(Arrays.asList("性能", "屏幕", "芯片", "显卡", "游戏", "轻薄", "创作", "办公"));
                } else if (lowerWord.equals("平板")) {
                    suggestions.addAll(Arrays.asList("性能", "屏幕", "办公", "创作", "高分辨率"));
                }
            }
            // 3. 如果是特征词
            else if (features.contains(lowerWord)) {
                // 添加相关品牌
                suggestions.addAll(brands);
                // 添加相关分类
                suggestions.addAll(categories);
                // 添加相关商品
                if (featureMap.containsKey(lowerWord)) {
                    suggestions.addAll(featureMap.get(lowerWord));
                }
            }
            // 4. 如果是商品名称
            else if (productMap.containsKey(lowerWord)) {
                // 添加相关品牌、分类、特征
                suggestions.addAll(productMap.get(lowerWord));
            }
            // 5. 其他情况，尝试模糊匹配
            else {
                // 模糊匹配品牌
                for (String brand : brands) {
                    if (brand.contains(lowerWord)) {
                        suggestions.add(brand);
                        if (brandMap.containsKey(brand)) {
                            suggestions.addAll(brandMap.get(brand));
                        }
                    }
                }
                // 模糊匹配分类
                for (String category : categories) {
                    if (category.contains(lowerWord)) {
                        suggestions.add(category);
                        if (categoryMap.containsKey(category)) {
                            suggestions.addAll(categoryMap.get(category));
                        }
                    }
                }
                // 模糊匹配特征
                for (String feature : features) {
                    if (feature.contains(lowerWord)) {
                        suggestions.add(feature);
                        if (featureMap.containsKey(feature)) {
                            suggestions.addAll(featureMap.get(feature));
                        }
                    }
                }
            }
        }
        
        // 后处理：去重、过滤、排序
        Set<String> uniqueSuggestions = new HashSet<>(suggestions);
        // 移除与查询词完全相同的建议
        uniqueSuggestions.remove(query);
        // 移除过短的建议（长度小于2）
        uniqueSuggestions.removeIf(s -> s.length() < 2);
        
        List<String> finalSuggestions = new ArrayList<>(uniqueSuggestions);
        // 根据建议的相关性进行排序
        Collections.sort(finalSuggestions, (a, b) -> {
            // 优先显示品牌和分类
            boolean aIsBrandOrCategory = brands.contains(a) || categories.contains(a);
            boolean bIsBrandOrCategory = brands.contains(b) || categories.contains(b);
            if (aIsBrandOrCategory && !bIsBrandOrCategory) return -1;
            if (!aIsBrandOrCategory && bIsBrandOrCategory) return 1;
            // 其次显示特征
            boolean aIsFeature = features.contains(a);
            boolean bIsFeature = features.contains(b);
            if (aIsFeature && !bIsFeature) return -1;
            if (!aIsFeature && bIsFeature) return 1;
            // 最后显示商品名称
            return a.compareTo(b);
        });
        
        // 限制最多返回10个建议
        return finalSuggestions.subList(0, Math.min(10, finalSuggestions.size()));
    }
    
    /**
     * 根据商品ID获取商品对象
     * @param productId 商品ID
     * @return 商品对象
     */
    private Product getProductById(int productId) {
        for (Product product : mockProducts) {
            if (product.getProductId() == productId) {
                return product;
            }
        }
        return null;
    }
    
    // 获取所有商品方法
    public List<Product> getAllProducts() {
        return new ArrayList<>(mockProducts);
    }
}