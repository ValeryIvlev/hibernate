package com.ex.service;

import com.ex.TransactionHelper;
import com.ex.entity.Client;
import com.ex.entity.Coupon;
import lombok.AllArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ClientService {
    private final SessionFactory sessionFactory;
    private final TransactionHelper transactionHelper;

    public Client saveClient(Client client) {
        return transactionHelper.executeInTransaction(session -> {
            session.persist(client);
            return client;
        });
    }

    public void deleteClient(Long id) {
        transactionHelper.executeInTransaction(session -> {
            Client client = session.get(Client.class, id);
            if (client != null) {
                session.remove(client);
            }
        });
    }

    public Client updateClient(Client client){
        return transactionHelper.executeInTransaction(session -> {
            return session.merge(client);
        });
    }

    public List<Client> findAll(){
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("""
                    SELECT DISTINCT c from Client c
                    left join fetch c.profile
                    """, Client.class)
                    .list();
        }
    }

    public void assignCoupons(Client client, List<Coupon> coupons) {
        transactionHelper.executeInTransaction(s -> {
            Client m = s.getReference(Client.class, client.getId());
            var existing = m.getCoupons().stream()
                    .map(Coupon::getId)
                    .collect(Collectors.toSet());

            for (Coupon c : coupons) {
                if (existing.add(c.getId())) {
                    m.getCoupons().add(s.getReference(Coupon.class, c.getId()));
                }
            }
        });
    }
}
