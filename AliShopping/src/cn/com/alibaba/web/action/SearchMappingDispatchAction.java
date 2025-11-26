package cn.com.alibaba.web.action;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.actions.MappingDispatchAction;

import cn.com.alibaba.biz.impl.SearchBusinessImpl;
import cn.com.alibaba.web.model.Product;

/**
 * SearchMappingDispatchAction 搜索相关的Action类
 * @author hadoop
 *
 */
public class SearchMappingDispatchAction extends MappingDispatchAction {
    private SearchBusinessImpl searchBusiness = new SearchBusinessImpl();

    /**
     * 处理搜索请求
     */
    public ActionForward search(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) {
        String keyword = request.getParameter("keyword");
        String categoryIdStr = request.getParameter("categoryId");
        String minPriceStr = request.getParameter("minPrice");
        String maxPriceStr = request.getParameter("maxPrice");
        String sortBy = request.getParameter("sortBy");

        int categoryId = 0;
        double minPrice = 0.0;
        double maxPrice = Double.MAX_VALUE;

        try {
            if (categoryIdStr != null && !categoryIdStr.isEmpty()) {
                categoryId = Integer.parseInt(categoryIdStr);
            }
            if (minPriceStr != null && !minPriceStr.isEmpty()) {
                minPrice = Double.parseDouble(minPriceStr);
            }
            if (maxPriceStr != null && !maxPriceStr.isEmpty()) {
                maxPrice = Double.parseDouble(maxPriceStr);
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

        List<Product> products = searchBusiness.searchWithFilters(keyword, categoryId, minPrice, maxPrice, sortBy);
        request.setAttribute("products", products);
        request.setAttribute("keyword", keyword);

        return mapping.findForward("searchResult");
    }

    /**
     * 获取搜索联想词
     */
    public ActionForward getSuggestions(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) {
        String keyword = request.getParameter("keyword");
        List<String> suggestions = searchBusiness.getSearchSuggestions(keyword);
        request.setAttribute("suggestions", suggestions);
        return mapping.findForward("suggestions");
    }

    /**
     * 获取热门搜索词
     */
    public ActionForward getHotKeywords(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) {
        List<String> hotKeywords = searchBusiness.getHotSearchKeywords();
        request.setAttribute("hotKeywords", hotKeywords);
        return mapping.findForward("hotKeywords");
    }
}
