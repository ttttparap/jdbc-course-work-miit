package com.robotservice.repository;

import com.robotservice.entity.Robot;
import com.robotservice.util.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class RobotRepository extends GenericRepository<Robot, Integer> {

    public RobotRepository() { super(Robot.class); }

    public Optional<Robot> findBySerialNumber(String serialNumber) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Robot> result = em.createQuery(
                            "SELECT r FROM Robot r WHERE r.serialNumber = :serialNumber", Robot.class)
                    .setParameter("serialNumber", serialNumber)
                    .getResultList();
            return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
        }
    }

    public List<Robot> findByOwnerId(int ownerId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT r FROM Robot r WHERE r.owner.id = :ownerId ORDER BY r.model", Robot.class)
                    .setParameter("ownerId", ownerId)
                    .getResultList();
        }
    }

    public List<Robot> findByManufacturer(String manufacturer) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT r FROM Robot r WHERE r.manufacturer = :manufacturer ORDER BY r.model", Robot.class)
                    .setParameter("manufacturer", manufacturer)
                    .getResultList();
        }
    }
}