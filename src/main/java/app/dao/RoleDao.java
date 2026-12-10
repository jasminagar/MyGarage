package app.dao;

import app.config.HibernateConfig;
import app.entities.Role;
import app.security.EnumRoles;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;

public class RoleDao {
    private final EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();

    public Role findRoleByName(EnumRoles role) {
        EntityManager em = emf.createEntityManager();

        try {
            return em.createQuery(
                            "SELECT r FROM Role r WHERE r.role = :role",
                            Role.class
                    ).setParameter("role", role)
                    .getSingleResult();

        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }
}
