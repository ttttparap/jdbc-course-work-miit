package com.robotservice.repository;

import com.robotservice.entity.Malfunction;
import com.robotservice.util.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class MalfunctionRepository extends GenericRepository<Malfunction, Integer> {

    public MalfunctionRepository() { super(Malfunction.class); }

    public List<Malfunction> findByType(String type) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT m FROM Malfunction m WHERE m.type = :type ORDER BY m.description", Malfunction.class)
                    .setParameter("type", type)
                    .getResultList();
        }
    }
}