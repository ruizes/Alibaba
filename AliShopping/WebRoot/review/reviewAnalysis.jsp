<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>商品评价分析</title>
<style type="text/css">
    .analysis-container {
        width: 80%;
        margin: 0 auto;
    }
    .analysis-header {
        text-align: center;
        margin-bottom: 30px;
    }
    .analysis-stats {
        display: flex;
        justify-content: space-around;
        margin-bottom: 30px;
        padding: 20px;
        background-color: #f5f5f5;
        border-radius: 5px;
    }
    .stat-item {
        text-align: center;
    }
    .stat-value {
        font-size: 24px;
        font-weight: bold;
        margin-bottom: 5px;
    }
    .stat-label {
        color: #666;
    }
    .keywords-section {
        margin-bottom: 30px;
    }
    .keywords-title {
        font-size: 18px;
        font-weight: bold;
        margin-bottom: 15px;
    }
    .keyword-tag {
        display: inline-block;
        padding: 5px 10px;
        margin: 5px;
        background-color: #e0e0e0;
        border-radius: 3px;
        font-size: 14px;
    }
    .positive-keyword {
        background-color: #e8f5e8;
        color: #2e7d32;
    }
    .negative-keyword {
        background-color: #ffebee;
        color: #c62828;
    }
    .chart-container {
        width: 100%;
        height: 400px;
        margin-bottom: 30px;
    }
</style>
</head>
<body>
    <div class="analysis-container">
        <div class="analysis-header">
            <h1>商品评价分析</h1>
            <p>商品ID：${productId}</p>
        </div>
        <div class="analysis-stats">
            <div class="stat-item">
                <div class="stat-value">${analysisResult.totalReviews}</div>
                <div class="stat-label">总评价数</div>
            </div>
            <div class="stat-item">
                <div class="stat-value">${analysisResult.averageRating}</div>
                <div class="stat-label">平均评分</div>
            </div>
            <div class="stat-item">
                <div class="stat-value">${analysisResult.positiveCount}</div>
                <div class="stat-label">好评数</div>
            </div>
            <div class="stat-item">
                <div class="stat-value">${analysisResult.negativeCount}</div>
                <div class="stat-label">差评数</div>
            </div>
        </div>
        <div class="keywords-section">
            <div class="keywords-title">好评关键词</div>
            <div class="keywords-list">
                <c:if test="${empty analysisResult.positiveKeywords}">
                    <p>暂无好评关键词</p>
                </c:if>
                <c:if test="${not empty analysisResult.positiveKeywords}">
                    <c:forEach items="${analysisResult.positiveKeywords}" var="keyword">
                        <span class="keyword-tag positive-keyword">${keyword}</span>
                    </c:forEach>
                </c:if>
            </div>
        </div>
        <div class="keywords-section">
            <div class="keywords-title">差评关键词</div>
            <div class="keywords-list">
                <c:if test="${empty analysisResult.negativeKeywords}">
                    <p>暂无差评关键词</p>
                </c:if>
                <c:if test="${not empty analysisResult.negativeKeywords}">
                    <c:forEach items="${analysisResult.negativeKeywords}" var="keyword">
                        <span class="keyword-tag negative-keyword">${keyword}</span>
                    </c:forEach>
                </c:if>
            </div>
        </div>
        <div class="chart-container">
            <h3>评分分布</h3>
            <div id="ratingChart" style="width: 100%; height: 350px;"></div>
        </div>
        
        <!-- 引入ECharts -->
        <script src="https://cdn.jsdelivr.net/npm/echarts@5.4.3/dist/echarts.min.js"></script>
        <script type="text/javascript">
            // 初始化评分分布柱状图
            var chartDom = document.getElementById('ratingChart');
            var myChart = echarts.init(chartDom);
            var option;
            
            // 模拟评分分布数据
            var ratingData = [
                { value: 120, name: '1星' },
                { value: 80, name: '2星' },
                { value: 60, name: '3星' },
                { value: 200, name: '4星' },
                { value: 350, name: '5星' }
            ];
            
            // 提取数据
            var names = ratingData.map(item => item.name);
            var values = ratingData.map(item => item.value);
            
            option = {
                title: {
                    text: '商品评分分布',
                    left: 'center'
                },
                tooltip: {
                    trigger: 'axis',
                    axisPointer: {
                        type: 'shadow'
                    }
                },
                grid: {
                    left: '3%',
                    right: '4%',
                    bottom: '3%',
                    containLabel: true
                },
                xAxis: {
                    type: 'category',
                    data: names,
                    axisLabel: {
                        interval: 0
                    }
                },
                yAxis: {
                    type: 'value',
                    name: '评价数量'
                },
                series: [
                    {
                        data: values,
                        type: 'bar',
                        name: '评价数量',
                        itemStyle: {
                            color: function(params) {
                                // 根据评分设置不同的颜色
                                var colors = ['#FF6B6B', '#FFD166', '#06D6A0', '#118AB2', '#073B4C'];
                                return colors[params.dataIndex];
                            }
                        }
                    }
                ]
            };
            
            option && myChart.setOption(option);
            
            // 响应式调整
            window.addEventListener('resize', function() {
                myChart.resize();
            });
        </script>
    </div>
</body>
</html>
