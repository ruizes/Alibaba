package cn.com.alibaba.dao.impl;

import java.util.List;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import cn.com.alibaba.web.model.Product;

/**
 * ProductDAOImpl 提供商品数据的数据库操作
 * 
 * @author hadoop
 * 
 */
public class ProductDAOImpl {
    private SessionFactory sessionFactory;
    
    public ProductDAOImpl() {
        // 初始化Hibernate会话工厂
        Configuration configuration = new Configuration().configure();
        sessionFactory = configuration.buildSessionFactory();
    }
	String AUTHOR;
	String BASEPRICE;
	String DESCRIPTION;
	String IMAGES;
	String NAME;
	String PAGES;
	String PUBLISH;

	/**
	 * ���ݳ־û��� Pojo ɾ�����ݿ�����Ӧ����.
	 * @param product
	 */
	public void delete(Product product) {

	}

	/**
	 * �鿴ȫ��ȫ����Ʒ
	 * @return
	 */
	public List findAllProducts() {
		List list=null;
		return list;
	}

	/**
	 * Find by author.
	 * @param object
	 * @return
	 */
	public List  findByAuthor(Object object) {
		List list=null;
		return list;
	}

	/**
	 * Find by baseprice.
	 * @param object
	 * @return
	 */
	public List  findByBaseprice(Object object) {
		List list=null;
		return list;
	}

	/**
	 * Find by Description.
	 * @param object
	 * @return
	 */
	public List  findByDescription(Object object) {
		List list=null;
		return list;
	}

	/**
	 * ���ݷ��� Pojo ȡ�����ݿ��е���Ӧ����.
	 * @param product
	 * @return
	 */
	public List findByExample(Product product) {
		List list=null;
		return list;
	}

	/**
	 * ���� Pojo ������ȡ�����ݿ��е���Ӧ����
	 * @param lg
	 * @return 
	 */
	public Product ProductfindById(Long lg) {
		Product product = null;
		return product;
	}

	/**
	 * Find by images
	 * @param object
	 * @return
	 */
	public List  findByImages(Object object) {
		List list=null;
		return list;
	}

	/**
	 * Find by name.
	 * @param object
	 * @return
	 */
	public List  findByName(Object object ) {
		List list=null;
		return list;
	}
	
	/**
	 * Find by Pages.
	 * @param object
	 * @return
	 */
	public List findByPages(Object object) {
		List list=null;
		return list;
	}

	/**
	 * ���� Pojo ����������Pojo ���Ե�ֵ�����ݿ���ȡ����Ӧ����.
	 * @param str
	 * @param obj
	 * @return
	 */
	public List findByProperty(String str, Object obj) {
		List list=null;
		return list;
	}

	/**
	 * Find by publish
	 * @param obj
	 * @return
	 */
	public List  findByPublish(Object obj) {
		List list=null;
		return list;
	}

	/**
	 * ������� Pojo �ٴα�ɳ־û��� Pojo
	 * @param product
	 */
	public void lock(Product product) {
		
	}

	/**
 * 合并给定的 Pojo， 使给定 Pojo 再次成为持久化 Pojo
 * @param product
 * @return
 */
public Product merge(Product product) {
    Session session = sessionFactory.openSession();
    session.beginTransaction();
    Product product1 = (Product) session.merge(product);
    session.getTransaction().commit();
    session.close();
    return product1;
}


/**
 * 保存未持久化的 Pojo到数据库
 * @param product
 */
public void save(Product product) {
    Session session = sessionFactory.openSession();
    session.beginTransaction();
    session.save(product);
    session.getTransaction().commit();
    session.close();
}

/**
 * 根据 Pojo 的状态，对数据库的记录进行更新或插入
 * @param product
 */
public void saveOrUpdate(Product product) {
    Session session = sessionFactory.openSession();
    session.beginTransaction();
    session.saveOrUpdate(product);
    session.getTransaction().commit();
    session.close();
}

/**
 * 搜索商品，支持关键词、分类和价格区间筛选
 * @param keyword
 * @param categoryId
 * @param minPrice
 * @param maxPrice
 * @return
 */
public List<Product> searchProducts(String keyword, int categoryId, double minPrice, double maxPrice) {
    Session session = sessionFactory.openSession();
    session.beginTransaction();
    
    // 构建HQL查询语句
    String hql = "FROM Product WHERE 1=1";
    if (keyword != null && !keyword.isEmpty()) {
        hql += " AND (name LIKE :keyword OR intro LIKE :keyword)";
    }
    if (categoryId > 0) {
        hql += " AND category_id = :categoryId";
    }
    if (minPrice > 0) {
        hql += " AND basePrice >= :minPrice";
    }
    if (maxPrice > 0) {
        hql += " AND basePrice <= :maxPrice";
    }
    
    Query query = session.createQuery(hql);
    
    // 设置查询参数
    if (keyword != null && !keyword.isEmpty()) {
        query.setParameter("keyword", "%" + keyword + "%");
    }
    if (categoryId > 0) {
        query.setParameter("categoryId", categoryId);
    }
    if (minPrice > 0) {
        query.setParameter("minPrice", minPrice);
    }
    if (maxPrice > 0) {
        query.setParameter("maxPrice", maxPrice);
    }
    
    List<Product> productList = query.list();
    session.getTransaction().commit();
    session.close();
    
    return productList;
}

}
