package com.robotservice.repository;

import com.robotservice.entity.Technician;
import com.robotservice.util.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class TechnicianRepository extends GenericRepository<Technician, Integer> {

    public TechnicianRepository() { super(Technician.class); }

    public List<Technician> findBySpecialization(String specialization) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT t FROM Technician t WHERE t.specialization = :specialization ORDER BY t.lastName", Technician.class)
                    .setParameter("specialization", specialization)
                    .getResultList();
        }
    }
}