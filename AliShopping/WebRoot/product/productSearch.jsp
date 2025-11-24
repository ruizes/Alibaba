<%@ page language="java" import="java.util.*" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
  <head>
    <base href="<%=basePath%>">
    
    <title>智能商品搜索</title>
    <meta http-equiv="pragma" content="no-cache">
    <meta http-equiv="cache-control" content="no-cache">
    <meta http-equiv="expires" content="0">    
    <meta http-equiv="keywords" content="keyword1,keyword2,keyword3">
    <meta http-equiv="description" content="This is my page">
    
    <style type="text/css">
        .search-container {
            margin: 20px auto;
            width: 80%;
            text-align: center;
        }
        .search-input {
            width: 50%;
            padding: 12px 20px;
            margin: 8px 0;
            box-sizing: border-box;
            border: 2px solid #ccc;
            border-radius: 4px;
            font-size: 16px;
        }
        .search-button {
            background-color: #4CAF50;
            color: white;
            padding: 12px 20px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            font-size: 16px;
            margin-left: 10px;
        }
        .search-button:hover {
            background-color: #45a049;
        }
        .filter-container {
            margin: 20px auto;
            width: 80%;
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 4px;
        }
        .filter-group {
            display: inline-block;
            margin-right: 20px;
        }
        .filter-group label {
            margin-right: 5px;
        }
        .filter-group select,
        .filter-group input {
            padding: 5px;
            border: 1px solid #ccc;
            border-radius: 4px;
        }
        .search-results {
            margin: 20px auto;
            width: 80%;
        }
        .product-item {
            border: 1px solid #ccc;
            border-radius: 4px;
            padding: 15px;
            margin-bottom: 15px;
            background-color: #f9f9f9;
        }
        .product-item h3 {
            margin-top: 0;
            color: #333;
        }
        .product-price {
            color: #ff4444;
            font-size: 18px;
            font-weight: bold;
        }
        .product-info {
            color: #666;
            font-size: 14px;
            margin-top: 5px;
        }
        .analysis-link {
            display: inline-block;
            margin-top: 10px;
            padding: 5px 10px;
            background-color: #2196F3;
            color: white;
            text-decoration: none;
            border-radius: 4px;
        }
        .analysis-link:hover {
            background-color: #1976D2;
        }
        .no-results {
            text-align: center;
            padding: 50px;
            color: #666;
            font-size: 18px;
        }
    </style>
  </head>
  
  <body>
    <div class="search-container">
        <h1>智能商品搜索</h1>
        <form action="productSearch.action" method="get">
            <input type="text" class="search-input" name="query" placeholder="请输入搜索关键词..." 
                   value="${query != null ? query : ''}">
            <button type="submit" class="search-button">搜索</button>
        </form>
    </div>
    
    <div class="filter-container">
        <h3>筛选条件</h3>
        <form action="productSearch.action" method="get">
            <input type="hidden" name="query" value="${query != null ? query : ''}">
            
            <div class="filter-group">
                <label for="categoryId">分类:</label>
                <select name="categoryId" id="categoryId">
                    <option value="0">全部</option>
                    <option value="1" ${categoryId == 1 ? 'selected' : ''}>小说</option>
                    <option value="2" ${categoryId == 2 ? 'selected' : ''}>文学</option>
                    <option value="3" ${categoryId == 3 ? 'selected' : ''}>商业</option>
                    <option value="4" ${categoryId == 4 ? 'selected' : ''}>艺术</option>
                </select>
            </div>
            
            <div class="filter-group">
                <label for="minPrice">最低价:</label>
                <input type="number" name="minPrice" id="minPrice" step="0.01" 
                       value="${minPrice > 0 ? minPrice : ''}">
            </div>
            
            <div class="filter-group">
                <label for="maxPrice">最高价:</label>
                <input type="number" name="maxPrice" id="maxPrice" step="0.01" 
                       value="${maxPrice > 0 ? maxPrice : ''}">
            </div>
            
            <button type="submit" class="search-button">筛选</button>
        </form>
    </div>
    
    <div class="search-results">
        <h2>搜索结果</h2>
        
        <c:if test="${not empty searchResults}">
            <c:forEach items="${searchResults}" var="product">
                <div class="product-item">
                    <h3>${product.name}</h3>
                    <div class="product-price">¥${product.basePrice}</div>
                    <div class="product-info">
                        分类: ${product.category_id == 1 ? '小说' : product.category_id == 2 ? '文学' : 
                                 product.category_id == 3 ? '商业' : product.category_id == 4 ? '艺术' : '其他'}
                        | 出版社: ${product.publish}
                        | 库存: ${product.stock}
                    </div>
                    <div class="product-info">简介: ${product.intro}</div>
                    <a href="productReviewAnalysis.action?productId=${product.product_id}" 
                       class="analysis-link">查看评价分析</a>
                </div>
            </c:forEach>
        </c:if>
        
        <c:if test="${empty searchResults}">
            <div class="no-results">
                <c:if test="${not empty query}">
                    没有找到符合条件的商品，请尝试其他关键词或筛选条件。
                </c:if>
                <c:if test="${empty query}">
                    请输入搜索关键词开始搜索。
                </c:if>
            </div>
        </c:if>
    </div>
  </body>
</html>