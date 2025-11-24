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
    
    // 拼写纠错方法
    private String spellCorrection(String query) {
        // 简单的拼写纠错实现
        Map<String, String> corrections = new HashMap<>();
        corrections.put("iphon", "iphone");
        corrections.put("huawe", "华为");
        corrections.put("xiaom", "小米");
        corrections.put("macbok", "macbook");
        corrections.put("laptop", "笔记本电脑");
        corrections.put("phone", "手机");
        corrections.put("pad", "平板");
        corrections.put("tablet", "平板");
        corrections.put("game", "游戏");
        corrections.put("performance", "性能");
        corrections.put("camera", "拍照");
        corrections.put("battery", "续航");
        corrections.put("screen", "屏幕");
        corrections.put("chip", "芯片");
        corrections.put("gpu", "显卡");
        
        String[] words = query.split("\\s+");
        StringBuilder corrected = new StringBuilder();
        for (String word : words) {
            if (corrections.containsKey(word.toLowerCase())) {
                corrected.append(corrections.get(word.toLowerCase())).append(" ");
            } else {
                corrected.append(word).append(" ");
            }
        }
        return corrected.toString().trim();
    }
    
    // 语义联想方法
    private List<String> semanticSuggestions(String query) {
        // 简单的语义联想实现
        Map<String, List<String>> suggestionsMap = new HashMap<>();
        suggestionsMap.put("iphone", Arrays.asList("iPhone 14 Pro", "iPhone 13", "iPhone 12", "苹果手机", "苹果笔记本"));
        suggestionsMap.put("华为", Arrays.asList("华为Mate 50 Pro", "华为P60", "华为nova 10", "华为笔记本", "华为平板"));
        suggestionsMap.put("小米", Arrays.asList("小米13 Ultra", "小米12", "小米11", "小米笔记本", "小米平板"));
        suggestionsMap.put("macbook", Arrays.asList("MacBook Pro 14", "MacBook Air", "苹果笔记本电脑", "M2芯片", "高分辨率屏幕"));
        suggestionsMap.put("笔记本电脑", Arrays.asList("游戏笔记本", "创作笔记本", "轻薄笔记本", "高性能笔记本", "办公笔记本"));
        suggestionsMap.put("手机", Arrays.asList("智能手机", "旗舰手机", "拍照手机", "游戏手机", "续航手机"));
        suggestionsMap.put("平板", Arrays.asList("平板电脑", "iPad", "华为平板", "小米平板", "三星平板"));
        suggestionsMap.put("游戏", Arrays.asList("游戏笔记本", "游戏手机", "游戏显卡", "高性能", "散热"));
        suggestionsMap.put("拍照", Arrays.asList("拍照手机", "徕卡影像", "哈苏认证", "蔡司认证", "高像素"));
        suggestionsMap.put("续航", Arrays.asList("续航手机", "长续航", "大电池", "快充", "电池容量"));
        suggestionsMap.put("屏幕", Arrays.asList("高分辨率屏幕", "OLED屏幕", "高刷新率", "屏幕素质", "护眼屏幕"));
        suggestionsMap.put("芯片", Arrays.asList("A16芯片", "M2 Pro芯片", "骁龙8 Gen 2", "天玑9200", "高性能芯片"));
        suggestionsMap.put("显卡", Arrays.asList("RTX 4070", "RTX 4080", "RTX 4060", "游戏显卡", "独立显卡"));
        
        List<String> suggestions = new ArrayList<>();
        String[] words = query.split("\\s+");
        for (String word : words) {
            if (suggestionsMap.containsKey(word.toLowerCase())) {
                suggestions.addAll(suggestionsMap.get(word.toLowerCase()));
            }
        }
        
        // 去重并限制数量
        Set<String> uniqueSuggestions = new HashSet<>(suggestions);
        return new ArrayList<>(uniqueSuggestions).subList(0, Math.min(5, uniqueSuggestions.size()));
    }
    
    /**
     * 拼写纠错
     * @param query 原始查询
     * @return 纠错后的查询
     */
    private String spellCorrection(String query) {
        // 简单的拼写纠错实现
        // 实际应用中可以使用更复杂的算法或第三方库
        if (query.equalsIgnoreCase("java编程思想4")) {
            return "Java编程思想（第4版）";
        }
        return query;
    }
    
    // 语义联想方法
    private List<String> semanticSuggestions(String query) {
        // 简单的语义联想实现
        Map<String, List<String>> suggestionsMap = new HashMap<>();
        suggestionsMap.put("iphone", Arrays.asList("iPhone 14 Pro", "iPhone 13", "iPhone 12", "苹果手机", "苹果笔记本"));
        suggestionsMap.put("华为", Arrays.asList("华为Mate 50 Pro", "华为P60", "华为nova 10", "华为笔记本", "华为平板"));
        suggestionsMap.put("小米", Arrays.asList("小米13 Ultra", "小米12", "小米11", "小米笔记本", "小米平板"));
        suggestionsMap.put("macbook", Arrays.asList("MacBook Pro 14", "MacBook Air", "苹果笔记本电脑", "M2芯片", "高分辨率屏幕"));
        suggestionsMap.put("笔记本电脑", Arrays.asList("游戏笔记本", "创作笔记本", "轻薄笔记本", "高性能笔记本", "办公笔记本"));
        suggestionsMap.put("手机", Arrays.asList("智能手机", "旗舰手机", "拍照手机", "游戏手机", "续航手机"));
        suggestionsMap.put("平板", Arrays.asList("平板电脑", "iPad", "华为平板", "小米平板", "三星平板"));
        suggestionsMap.put("游戏", Arrays.asList("游戏笔记本", "游戏手机", "游戏显卡", "高性能", "散热"));
        suggestionsMap.put("拍照", Arrays.asList("拍照手机", "徕卡影像", "哈苏认证", "蔡司认证", "高像素"));
        suggestionsMap.put("续航", Arrays.asList("续航手机", "长续航", "大电池", "快充", "电池容量"));
        suggestionsMap.put("屏幕", Arrays.asList("高分辨率屏幕", "OLED屏幕", "高刷新率", "屏幕素质", "护眼屏幕"));
        suggestionsMap.put("芯片", Arrays.asList("A16芯片", "M2 Pro芯片", "骁龙8 Gen 2", "天玑9200", "高性能芯片"));
        suggestionsMap.put("显卡", Arrays.asList("RTX 4070", "RTX 4080", "RTX 4060", "游戏显卡", "独立显卡"));
        
        List<String> suggestions = new ArrayList<>();
        String[] words = query.split("\\s+");
        for (String word : words) {
            if (suggestionsMap.containsKey(word.toLowerCase())) {
                suggestions.addAll(suggestionsMap.get(word.toLowerCase()));
            }
        }
        
        // 去重并限制数量
        Set<String> uniqueSuggestions = new HashSet<>(suggestions);
        return new ArrayList<>(uniqueSuggestions).subList(0, Math.min(5, uniqueSuggestions.size()));
    }
    
    // 智能搜索方法（带参数）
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
    
    /**
     * 根据商品ID获取商品对象
     * @param productId 商品ID
     * @return 商品对象
     */
    private Product getProductById(int productId) {
        for (Product product : productList) {
            if (product.getProduct_id() == productId) {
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