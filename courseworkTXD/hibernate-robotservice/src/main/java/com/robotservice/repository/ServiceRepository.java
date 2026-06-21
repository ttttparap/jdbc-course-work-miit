package com.robotservice.repository;

import com.robotservice.entity.Service;
import com.robotservice.util.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ServiceRepository extends GenericRepository<Service, Integer> {

    public ServiceRepository() { super(Service.class); }

    public List<Service> findByRobotId(int robotId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT s FROM Service s WHERE s.robot.id = :robotId ORDER BY s.warrantyEndDate DESC", Service.class)
                    .setParameter("robotId", robotId)
                    .getResultList();
        }
    }

    public List<Service> findByCostGreaterThan(BigDecimal cost) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT s FROM Service s WHERE s.totalCost > :cost ORDER BY s.totalCost DESC", Service.class)
                    .setParameter("cost", cost)
                    .getResultList();
        }
    }

    public List<Service> findByWarrantyBefore(LocalDate date) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT s FROM Service s WHERE s.warrantyEndDate < :date ORDER BY s.warrantyEndDate", Service.class)
                    .setParameter("date", date)
                    .getResultList();
        }
    }
}
