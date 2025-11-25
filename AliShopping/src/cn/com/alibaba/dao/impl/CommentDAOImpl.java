package cn.com.alibaba.dao.impl;

import java.util.List;

import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import cn.com.alibaba.web.model.Comment;

/**
 * CommentDAOImpl 提供评论数据的数据库操作
 * 
 * @author hadoop
 * 
 */
public class CommentDAOImpl {
    private SessionFactory sessionFactory;
    
    public CommentDAOImpl() {
        // 初始化Hibernate会话工厂
        Configuration configuration = new Configuration().configure();
        sessionFactory = configuration.buildSessionFactory();
    }
    /**
     * 根据商品ID查找评论
     * @param productId
     * @return
     */
    public List<Comment> findCommentsByProductId(int productId) {
        Session session = sessionFactory.openSession();
        session.beginTransaction();
        
        // 构建HQL查询语句
        String hql = "FROM Comment WHERE product_id = :productId ORDER BY comment_time DESC";
        Query query = session.createQuery(hql);
        query.setParameter("productId", productId);
        
        List<Comment> commentList = query.list();
        session.getTransaction().commit();
        session.close();
        
        return commentList;
    }

    /**
     * 根据用户ID查找评论
     * @param username
     * @return
     */
    public List<Comment> findCommentsByUsername(String username) {
        Session session = sessionFactory.openSession();
        session.beginTransaction();
        
        // 构建HQL查询语句
        String hql = "FROM Comment WHERE username = :username ORDER BY comment_time DESC";
        Query query = session.createQuery(hql);
        query.setParameter("username", username);
        
        List<Comment> commentList = query.list();
        session.getTransaction().commit();
        session.close();
        
        return commentList;
    }

    /**
     * 保存评论
     * @param comment
     */
    public void saveComment(Comment comment) {
        Session session = sessionFactory.openSession();
        session.beginTransaction();
        
        session.save(comment);
        
        session.getTransaction().commit();
        session.close();
    }

    /**
     * 删除评论
     * @param comment
     */
    public void deleteComment(Comment comment) {
        Session session = sessionFactory.openSession();
        session.beginTransaction();
        
        session.delete(comment);
        
        session.getTransaction().commit();
        session.close();
    }

    /**
     * 查找所有评论
     * @return
     */
    public List<Comment> findAllComments() {
        Session session = sessionFactory.openSession();
        session.beginTransaction();
        
        // 构建HQL查询语句
        String hql = "FROM Comment ORDER BY comment_time DESC";
        Query query = session.createQuery(hql);
        
        List<Comment> commentList = query.list();
        session.getTransaction().commit();
        session.close();
        
        return commentList;
    }
}