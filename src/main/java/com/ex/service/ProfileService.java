package com.ex.service;

import com.ex.TransactionHelper;
import com.ex.entity.Coupon;
import com.ex.entity.Profile;
import lombok.AllArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ProfileService {
    private final SessionFactory sessionFactory;
    private final TransactionHelper transactionHelper;


    public Profile saveProfile(Profile profile) {
        return transactionHelper.executeInTransaction(session -> {
            session.persist(profile);
            return profile;
        });
    }

    public void deleteProfile(Long id) {
        transactionHelper.executeInTransaction(session -> {
            Profile profile = session.get(Profile.class, id);
            if (profile != null) {
                session.remove(profile);
            }
        });
    }

    public Profile updateProfile(Profile profile){
        return transactionHelper.executeInTransaction(session -> {
            return session.merge(profile);
        });
    }

    public List<Profile> findAll(){
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("""
                    SELECT DISTINCT p from Profile p
                    left join fetch p.client
                    """, Profile.class)
                    .list();
        }
    }
}
