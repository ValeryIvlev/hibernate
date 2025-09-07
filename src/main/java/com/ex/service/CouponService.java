package com.ex.service;

import com.ex.TransactionHelper;
import com.ex.entity.Coupon;
import lombok.AllArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CouponService {

    private final SessionFactory sessionFactory;
    private final TransactionHelper transactionHelper;

    public Coupon saveCoupon(Coupon coupon) {
        return transactionHelper.executeInTransaction(session -> {
            session.persist(coupon);
            return coupon;
        });
    }

    public void deleteCoupon(Long id) {
        transactionHelper.executeInTransaction(session -> {
            Coupon coupon = session.get(Coupon.class, id);
            if (coupon != null) {
                session.remove(coupon);
            }
        });
    }

    public Coupon updateCoupon(Coupon coupon){
        return transactionHelper.executeInTransaction(session -> {
            return session.merge(coupon);
        });
    }

    public List<Coupon> findAll(){
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("""
                    SELECT DISTINCT c from Coupon c
                    """, Coupon.class)
                    .list();
        }
    }

    public List<Coupon> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return java.util.Collections.emptyList();
        try (Session s = sessionFactory.openSession()) {
            return s.createQuery("""
            SELECT c FROM Coupon c
            WHERE c.id IN :ids
            """, Coupon.class)
                    .setParameter("ids", ids)
                    .list();
        }
    }
}
