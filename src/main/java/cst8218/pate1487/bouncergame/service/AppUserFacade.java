package cst8218.pate1487.bouncergame.service;

import cst8218.pate1487.bouncergame.security.AppUser;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

/**
 * AppUserFacade provides CRUD and lookup operations for AppUser accounts.
 */
@Stateless
public class AppUserFacade extends AbstractFacade<AppUser> {

    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AppUserFacade() {
        super(AppUser.class);
    }

    public AppUser findByUsername(String username) {
        return em.createQuery("SELECT u FROM AppUser u WHERE u.username = :username", AppUser.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<AppUser> findAllOrdered() {
        return em.createQuery("SELECT u FROM AppUser u ORDER BY u.username", AppUser.class)
                .getResultList();
    }
}
