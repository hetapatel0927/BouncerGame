package cst8218.pate1487.bouncergame.service;

import cst8218.pate1487.bouncergame.security.AppGroup;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * AppGroupFacade provides CRUD access to AppGroup entities.
 */
@Stateless
public class AppGroupFacade extends AbstractFacade<AppGroup> {

    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AppGroupFacade() {
        super(AppGroup.class);
    }

    public AppGroup findByName(String groupName) {
        return em.createQuery("SELECT g FROM AppGroup g WHERE g.groupName = :name", AppGroup.class)
                .setParameter("name", groupName)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}
