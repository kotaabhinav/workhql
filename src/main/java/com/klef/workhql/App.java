package com.klef.workhql;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.klef.workhql.entity.Product;
import com.klef.workhql.util.HibernateUtil;

public class App {

    public static void main(String[] args) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        // Insert 8 products
        session.persist(new Product("Laptop", "Electronics", 55000, 10));
        session.persist(new Product("Mobile", "Electronics", 20000, 25));
        session.persist(new Product("Tablet", "Electronics", 30000, 12));
        session.persist(new Product("Printer", "Electronics", 15000, 5));
        session.persist(new Product("Chair", "Furniture", 2500, 50));
        session.persist(new Product("Table", "Furniture", 7000, 20));
        session.persist(new Product("Pen", "Stationery", 20, 200));
        session.persist(new Product("Notebook", "Stationery", 50, 150));

        tx.commit();

        // Sorting ASC
        session.createQuery("FROM Product ORDER BY price ASC",
                Product.class).list().forEach(System.out::println);

        // Sorting DESC
        session.createQuery("FROM Product ORDER BY price DESC",
                Product.class).list().forEach(System.out::println);

        // Sort by quantity highest first
        session.createQuery("FROM Product ORDER BY quantity DESC",
                Product.class).list().forEach(System.out::println);

        // Pagination First 3
        Query<Product> page1 = session.createQuery(
                "FROM Product", Product.class);
        page1.setFirstResult(0);
        page1.setMaxResults(3);
        page1.list().forEach(System.out::println);

        // Pagination Next 3
        Query<Product> page2 = session.createQuery(
                "FROM Product", Product.class);
        page2.setFirstResult(3);
        page2.setMaxResults(3);
        page2.list().forEach(System.out::println);

        // Aggregate Count
        Long total = session.createQuery(
                "SELECT COUNT(p) FROM Product p",
                Long.class).uniqueResult();
        System.out.println("Total Products: " + total);

        Long available = session.createQuery(
                "SELECT COUNT(p) FROM Product p WHERE quantity > 0",
                Long.class).uniqueResult();
        System.out.println("Available Products: " + available);

        // GROUP BY description
        List<Object[]> grouped = session.createQuery(
                "SELECT description, COUNT(*) FROM Product GROUP BY description",
                Object[].class).list();

        for(Object[] row : grouped) {
            System.out.println(row[0] + " -> " + row[1]);
        }

        // MIN & MAX
        Object[] minMax = session.createQuery(
                "SELECT MIN(price), MAX(price) FROM Product",
                Object[].class).uniqueResult();

        System.out.println("Min Price: " + minMax[0]);
        System.out.println("Max Price: " + minMax[1]);

        // WHERE price range
        session.createQuery(
                "FROM Product WHERE price BETWEEN 1000 AND 30000",
                Product.class).list().forEach(System.out::println);

        // LIKE operations
        session.createQuery(
                "FROM Product WHERE name LIKE 'M%'",
                Product.class).list().forEach(System.out::println);

        session.createQuery(
                "FROM Product WHERE name LIKE '%e'",
                Product.class).list().forEach(System.out::println);

        session.createQuery(
                "FROM Product WHERE name LIKE '%top%'",
                Product.class).list().forEach(System.out::println);

        session.createQuery(
                "FROM Product WHERE LENGTH(name)=5",
                Product.class).list().forEach(System.out::println);

        session.close();
        HibernateUtil.getSessionFactory().close();
    }
}
