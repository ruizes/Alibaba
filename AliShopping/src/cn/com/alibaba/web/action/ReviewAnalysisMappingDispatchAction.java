package cn.com.alibaba.web.action;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.actions.MappingDispatchAction;

import cn.com.alibaba.biz.impl.ReviewBusinessImpl;

/**
 * ReviewAnalysisMappingDispatchAction 评价分析相关的Action类
 * @author hadoop
 *
 */
public class ReviewAnalysisMappingDispatchAction extends MappingDispatchAction {
    private ReviewBusinessImpl reviewBusiness = new ReviewBusinessImpl();

    /**
     * 分析商品评价
     */
    public ActionForward analyzeReviews(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) {
        String productIdStr = request.getParameter("productId");
        int productId = 0;

        try {
            if (productIdStr != null && !productIdStr.isEmpty()) {
                productId = Integer.parseInt(productIdStr);
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

        ReviewAnalysisResult result = reviewBusiness.analyzeProductReviews(productId);
        request.setAttribute("analysisResult", result);
        request.setAttribute("productId", productId);

        return mapping.findForward("reviewAnalysis");
    }
}

/**
 * 评价分析结果类（与业务逻辑层的类对应）
 */
class ReviewAnalysisResult {
    private java.util.List<String> positiveKeywords;
    private java.util.List<String> negativeKeywords;
    private double averageRating;
    private int totalReviews;
    private int positiveCount;
    private int negativeCount;

    // getter和setter方法
    public java.util.List<String> getPositiveKeywords() {
        return positiveKeywords;
    }

    public void setPositiveKeywords(java.util.List<String> positiveKeywords) {
        this.positiveKeywords = positiveKeywords;
    }

    public java.util.List<String> getNegativeKeywords() {
        return negativeKeywords;
    }

    public void setNegativeKeywords(java.util.List<String> negativeKeywords) {
        this.negativeKeywords = negativeKeywords;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(int totalReviews) {
        this.totalReviews = totalReviews;
    }

    public int getPositiveCount() {
        return positiveCount;
    }

    public void setPositiveCount(int positiveCount) {
        this.positiveCount = positiveCount;
    }

    public int getNegativeCount() {
        return negativeCount;
    }

    public void setNegativeCount(int negativeCount) {
        this.negativeCount = negativeCount;
    }
}
