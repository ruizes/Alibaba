package cn.com.alibaba.biz.impl;

import java.util.List;

import cn.com.alibaba.web.model.Comment;
import cn.com.alibaba.dao.impl.CommentDAOImpl;
import cn.com.alibaba.util.CommentAnalysisUtil;

/**
 * CommentBusinessImpl 评论业务实现类
 * 
 * @author hadoop
 * 
 */
public class CommentBusinessImpl {
    private CommentDAOImpl commentDAO;
    
    public CommentBusinessImpl() {
        commentDAO = new CommentDAOImpl();
    }
    /**
     * 根据商品ID获取评论列表
     * @param productId
     * @return
     */
    public List<Comment> getCommentsByProductId(int productId) {
        List<Comment> list = null;
        
        try {
            list = commentDAO.findCommentsByProductId(productId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return list;
    }

    /**
     * 根据用户ID获取评论列表
     * @param username
     * @return
     */
    public List<Comment> getCommentsByUsername(String username) {
        List<Comment> list = null;
        
        try {
            list = commentDAO.findCommentsByUsername(username);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return list;
    }

    /**
     * 添加评论
     * @param comment
     */
    public void addComment(Comment comment) {
        try {
            commentDAO.saveComment(comment);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 删除评论
     * @param commentId
     */
    public void deleteComment(int commentId) {
        try {
            Comment comment = new Comment();
            comment.setComment_id(commentId);
            commentDAO.deleteComment(comment);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取所有评论
     * @return
     */
    public List<Comment> getAllComments() {
        List<Comment> list = null;
        
        try {
            list = commentDAO.findAllComments();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return list;
    }
    
    /**
     * 分析商品评论，提取好评关键词和差评热点
     * @param productId
     * @return
     */
    public java.util.Map<String, Object> analyzeProductComments(int productId) {
        java.util.Map<String, Object> analysisResult = null;
        
        try {
            List<Comment> comments = commentDAO.findCommentsByProductId(productId);
            analysisResult = CommentAnalysisUtil.analyzeComments(comments);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return analysisResult;
    }
}