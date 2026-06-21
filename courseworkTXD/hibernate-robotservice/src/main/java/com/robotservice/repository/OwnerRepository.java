package com.robotservice.repository;

import com.robotservice.entity.Owner;
import com.robotservice.util.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class OwnerRepository extends GenericRepository<Owner, Integer> {

    public OwnerRepository() { super(Owner.class); }

    public Optional<Owner> findByPassport(String passport) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Owner> result = em.createQuery(
                            "SELECT o FROM Owner o WHERE o.passport = :passport", Owner.class)
                    .setParameter("passport", passport)
                    .getResultList();
            return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
        }
    }

    public List<Owner> findByLastName(String lastName) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT o FROM Owner o WHERE o.lastName = :lastName ORDER BY o.firstName", Owner.class)
                    .setParameter("lastName", lastName)
                    .getResultList();
        }
    }
}