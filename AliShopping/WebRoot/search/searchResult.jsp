<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>搜索结果</title>
<style type="text/css">
    .product-item {
        border: 1px solid #ddd;
        padding: 10px;
        margin: 10px 0;
        border-radius: 5px;
    }
    .product-name {
        font-size: 16px;
        font-weight: bold;
        margin-bottom: 5px;
    }
    .product-price {
        color: #ff0000;
        font-size: 14px;
        margin-bottom: 5px;
    }
    .product-intro {
        color: #666;
        font-size: 12px;
        line-height: 1.5;
    }
    .search-filters {
        border: 1px solid #ddd;
        padding: 10px;
        margin-bottom: 20px;
        border-radius: 5px;
    }
    .filter-item {
        margin-bottom: 10px;
    }
    .filter-label {
        font-weight: bold;
        margin-right: 10px;
    }
</style>
</head>
<body>
    <h1>搜索结果</h1>
    <div class="search-filters">
        <h3>筛选条件</h3>
        <form action="search" method="get">
            <input type="hidden" name="keyword" value="${keyword}">
            <div class="filter-item">
                <span class="filter-label">分类：</span>
                <select name="categoryId">
                    <option value="0">全部分类</option>
                    <!-- 这里需要动态加载分类列表 -->
                </select>
            </div>
            <div class="filter-item">
                <span class="filter-label">价格区间：</span>
                <input type="text" name="minPrice" placeholder="最低价格">
                <span>-</span>
                <input type="text" name="maxPrice" placeholder="最高价格">
            </div>
            <div class="filter-item">
                <span class="filter-label">排序：</span>
                <select name="sortBy">
                    <option value="default">默认排序</option>
                    <option value="price_asc">价格从低到高</option>
                    <option value="price_desc">价格从高到低</option>
                    <option value="rating">评分最高</option>
                    <option value="sales">销量最高</option>
                </select>
            </div>
            <input type="submit" value="筛选">
        </form>
    </div>
    <div class="search-results">
        <c:if test="${empty products}">
            <p>没有找到相关商品</p>
        </c:if>
        <c:if test="${not empty products}">
            <p>找到 ${products.size()} 个商品</p>
            <c:forEach items="${products}" var="product">
                <div class="product-item">
                    <div class="product-name">${product.name}</div>
                    <div class="product-price">价格：¥${product.basePrice}</div>
                    <div class="product-intro">${product.intro}</div>
                    <a href="productDetail?productId=${product.product_id}">查看详情</a>
                </div>
            </c:forEach>
        </c:if>
    </div>
</body>
</html>
