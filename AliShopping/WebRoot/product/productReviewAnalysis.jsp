<%@ page language="java" import="java.util.*" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
  <head>
    <base href="<%=basePath%>">
    
    <title>商品评价分析</title>
    <meta http-equiv="pragma" content="no-cache">
    <meta http-equiv="cache-control" content="no-cache">
    <meta http-equiv="expires" content="0">    
    <meta http-equiv="keywords" content="keyword1,keyword2,keyword3">
    <meta http-equiv="description" content="This is my page">
    
    <style type="text/css">
        .analysis-container {
            margin: 20px auto;
            width: 90%;
        }
        .header {
            text-align: center;
            margin-bottom: 30px;
        }
        .header h1 {
            color: #333;
        }
        .rating-summary {
            text-align: center;
            margin-bottom: 30px;
        }
        .average-rating {
            font-size: 48px;
            font-weight: bold;
            color: #FF9800;
            margin-bottom: 10px;
        }
        .rating-text {
            font-size: 24px;
            color: #666;
        }
        .review-count {
            font-size: 16px;
            color: #999;
            margin-top: 10px;
        }
        .charts-container {
            display: flex;
            justify-content: space-around;
            margin-bottom: 30px;
        }
        .chart {
            width: 45%;
            padding: 20px;
            border: 1px solid #ccc;
            border-radius: 4px;
            background-color: #f9f9f9;
        }
        .chart h3 {
            text-align: center;
            color: #333;
            margin-bottom: 20px;
        }
        .rating-distribution {
            width: 100%;
            height: 200px;
            position: relative;
        }
        .rating-bar {
            display: flex;
            align-items: center;
            margin-bottom: 10px;
        }
        .rating-label {
            width: 50px;
            text-align: right;
            margin-right: 10px;
            color: #666;
        }
        .rating-bar-container {
            flex: 1;
            height: 20px;
            background-color: #f0f0f0;
            border-radius: 10px;
            overflow: hidden;
        }
        .rating-bar-fill {
            height: 100%;
            background-color: #4CAF50;
            transition: width 0.3s ease;
        }
        .rating-percentage {
            width: 50px;
            text-align: left;
            margin-left: 10px;
            color: #666;
        }
        .word-cloud {
            width: 100%;
            height: 300px;
            position: relative;
        }
        .keyword {
            position: absolute;
            color: #333;
            text-decoration: none;
            transition: all 0.3s ease;
        }
        .keyword:hover {
            color: #4CAF50;
            transform: scale(1.1);
        }
        .positive-keyword {
            color: #4CAF50;
        }
        .negative-keyword {
            color: #f44336;
        }
        .back-link {
            display: inline-block;
            margin-bottom: 20px;
            padding: 10px 20px;
            background-color: #2196F3;
            color: white;
            text-decoration: none;
            border-radius: 4px;
        }
        .back-link:hover {
            background-color: #1976D2;
        }
        .no-analysis {
            text-align: center;
            padding: 100px;
            color: #666;
            font-size: 20px;
        }
    </style>
    
    <script type="text/javascript">
        function generateWordCloud(containerId, keywords, isPositive) {
            var container = document.getElementById(containerId);
            container.innerHTML = '';
            
            if (!keywords || Object.keys(keywords).length === 0) {
                container.innerHTML = '<p style="text-align: center; color: #999; padding: 100px;">暂无关键词数据</p>';
                return;
            }
            
            var maxCount = Math.max.apply(null, Object.values(keywords));
            var minCount = Math.min.apply(null, Object.values(keywords));
            
            var containerWidth = container.offsetWidth;
            var containerHeight = container.offsetHeight;
            
            Object.keys(keywords).forEach(function(keyword, index) {
                var count = keywords[keyword];
                var size = Math.round(16 + (count - minCount) / (maxCount - minCount) * 24);
                
                var x = Math.random() * (containerWidth - size * 2);
                var y = Math.random() * (containerHeight - size * 2);
                
                var element = document.createElement('span');
                element.className = 'keyword ' + (isPositive ? 'positive-keyword' : 'negative-keyword');
                element.textContent = keyword;
                element.style.fontSize = size + 'px';
                element.style.left = x + 'px';
                element.style.top = y + 'px';
                element.style.zIndex = Math.round(size);
                
                container.appendChild(element);
            });
        }
        
        window.onload = function() {
            // 生成好评关键词云
            <c:if test="${analysisResult.success}">
                var positiveKeywords = ${positiveWordCloudJson};
                generateWordCloud('positiveWordCloud', positiveKeywords, true);
                
                var negativeKeywords = ${negativeWordCloudJson};
                generateWordCloud('negativeWordCloud', negativeKeywords, false);
            </c:if>
        };
    </script>
  </head>
  
  <body>
    <div class="analysis-container">
        <a href="productToSearch.action" class="back-link">返回搜索页面</a>
        
        <c:if test="${analysisResult.success}">
            <div class="header">
                <h1>商品评价分析报告</h1>
                <h2>商品ID: ${productId}</h2>
            </div>
            
            <div class="rating-summary">
                <div class="average-rating">${analysisResult.averageRating}</div>
                <div class="rating-text">
                    <c:if test="${analysisResult.averageRating >= 4.5}">非常满意</c:if>
                    <c:if test="${analysisResult.averageRating >= 3.5 && analysisResult.averageRating < 4.5}">满意</c:if>
                    <c:if test="${analysisResult.averageRating >= 2.5 && analysisResult.averageRating < 3.5}">一般</c:if>
                    <c:if test="${analysisResult.averageRating >= 1.5 && analysisResult.averageRating < 2.5}">不满意</c:if>
                    <c:if test="${analysisResult.averageRating < 1.5}">非常不满意</c:if>
                </div>
                <div class="review-count">共${analysisResult.reviewCount}条评价</div>
            </div>
            
            <div class="charts-container">
                <div class="chart">
                    <h3>评分分布</h3>
                    <div class="rating-distribution">
                        <c:forEach items="${analysisResult.visualizationData.ratingDistribution}" var="entry">
                            <div class="rating-bar">
                                <div class="rating-label">${entry.key}</div>
                                <div class="rating-bar-container">
                                    <div class="rating-bar-fill" style="width: ${entry.value}%"></div>
                                </div>
                                <div class="rating-percentage">${entry.value}%</div>
                            </div>
                        </c:forEach>
                    </div>
                </div>
                
                <div class="chart">
                    <h3>好评关键词云</h3>
                    <div id="positiveWordCloud" class="word-cloud"></div>
                </div>
            </div>
            
            <div class="charts-container">
                <div class="chart">
                    <h3>差评关键词云</h3>
                    <div id="negativeWordCloud" class="word-cloud"></div>
                </div>
                
                <div class="chart">
                    <h3>关键词统计</h3>
                    <div style="height: 300px; overflow-y: auto;">
                        <h4>好评关键词</h4>
                        <c:forEach items="${analysisResult.positiveKeywords}" var="keyword">
                            <div style="margin-bottom: 5px;">
                                <span style="color: #4CAF50; font-weight: bold;">${keyword.keyword}</span>
                                <span style="color: #666; margin-left: 10px;">出现次数: ${keyword.count}</span>
                            </div>
                        </c:forEach>
                        
                        <h4 style="margin-top: 20px;">差评关键词</h4>
                        <c:forEach items="${analysisResult.negativeKeywords}" var="keyword">
                            <div style="margin-bottom: 5px;">
                                <span style="color: #f44336; font-weight: bold;">${keyword.keyword}</span>
                                <span style="color: #666; margin-left: 10px;">出现次数: ${keyword.count}</span>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </div>
        </c:if>
        
        <c:if test="${!analysisResult.success}">
            <div class="no-analysis">
                ${analysisResult.message}
            </div>
        </c:if>
    </div>
    
    <script type="text/javascript">
        // 将Java Map转换为JSON对象
        <c:if test="${analysisResult.success}">
            var positiveWordCloudJson = {
                <c:forEach items="${analysisResult.visualizationData.positiveWordCloud}" var="entry" varStatus="status">
                    '${entry.key}': ${entry.value}<c:if test="${!status.last}">,</c:if>
                </c:forEach>
            };
            
            var negativeWordCloudJson = {
                <c:forEach items="${analysisResult.visualizationData.negativeWordCloud}" var="entry" varStatus="status">
                    '${entry.key}': ${entry.value}<c:if test="${!status.last}">,</c:if>
                </c:forEach>
            };
        </c:if>
    </script>
  </body>
</html>