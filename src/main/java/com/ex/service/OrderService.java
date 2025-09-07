package com.ex.service;

import com.ex.TransactionHelper;
import com.ex.entity.Order;
import com.ex.entity.Profile;
import lombok.AllArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class OrderService {
    private final SessionFactory sessionFactory;
    private final TransactionHelper transactionHelper;


    public Order saveOrder(Order order) {
        return transactionHelper.executeInTransaction(session -> {
            session.persist(order);
            return order;
        });
    }

    public void deleteOrder(Long id) {
        transactionHelper.executeInTransaction(session -> {
            Order order = session.get(Order.class, id);
            if (order != null) {
                session.remove(order);
            }
        });
    }

    public Order updateOrder(Order order){
        return transactionHelper.executeInTransaction(session -> {
            return session.merge(order);
        });
    }

    public List<Order> findAll(){
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("""
                    SELECT DISTINCT o from Order o
                    left join fetch o.client c
                    left join fetch c.profile
                    """, Order.class)
                    .list();
        }
    }

    public List<Order> findByStatus(String status) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("""
            SELECT DISTINCT o FROM Order o
            LEFT JOIN FETCH o.client c
            LEFT JOIN FETCH c.profile
            WHERE lower(o.status) = lower(:status)
            """, Order.class)
                    .setParameter("status", status)
                    .list();
        }
    }
}
