package com.robotservice.repository;

import com.robotservice.entity.Part;
import com.robotservice.util.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.util.List;

public class PartRepository extends GenericRepository<Part, Integer> {

    public PartRepository() { super(Part.class); }

    public List<Part> findByPriceRange(BigDecimal min, BigDecimal max) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT p FROM Part p WHERE p.price BETWEEN :min AND :max ORDER BY p.price", Part.class)
                    .setParameter("min", min)
                    .setParameter("max", max)
                    .getResultList();
        }
    }

    public List<Part> findByQuantityGreaterThan(int quantity) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT p FROM Part p WHERE p.quantity > :quantity ORDER BY p.name", Part.class)
                    .setParameter("quantity", quantity)
                    .getResultList();
        }
    }
}