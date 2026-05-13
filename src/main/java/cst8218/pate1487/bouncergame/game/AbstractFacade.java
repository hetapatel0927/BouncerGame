/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8218.pate1487.bouncergame.game;

import jakarta.persistence.EntityManager;
import java.util.List;

/**
 * AbstractFacade is a generic base class that provides common database operations
 * (Create, Read, Update, Delete) for any JPA entity type.
 * Subclasses like BouncerFacade extend this and specify the entity type.
 * This hides the complexity of JPA from the rest of the application.
 *
 * @param <T> The type of entity this facade manages (e.g., Bouncer)
 * @author Rahil28
 */ 
public abstract class AbstractFacade<T> {

    /** The class type of the entity being managed (e.g., Bouncer.class) */
    private final Class<T> entityClass;

    /**
     * Constructor — stores the entity class so JPA knows which table to work with.
     * @param entityClass the Class object of the entity
     */
    public AbstractFacade(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    /**
     * Returns the EntityManager used to talk to the database.
     * Subclasses must implement this — provided via @PersistenceContext injection.
     * @return 
     */
    protected abstract EntityManager getEntityManager();

    /**
     * Saves a new entity to the database.
     * @param entity the new entity to persist
     */
    public void create(T entity) {
        getEntityManager().persist(entity);
    }

    /**
     * Updates an existing entity in the database with new values.
     * @param entity the entity with updated values
     */
    public void edit(T entity) {
        getEntityManager().merge(entity);
    }

    /**
     * Deletes an entity from the database.
     * @param entity the entity to remove
     */
    public void remove(T entity) {
        getEntityManager().remove(getEntityManager().merge(entity));
    }

    /**
     * Finds a single entity by its primary key (ID).
     * Returns null if not found.
     * @param id the primary key value
     * @return the found entity, or null
     */
    public T find(Object id) {
        return getEntityManager().find(entityClass, id);
    }

    /**
     * Returns ALL entities of this type from the database as a list.
     * @return a list of all entities
     */
    public List<T> findAll() {
        jakarta.persistence.criteria.CriteriaQuery cq =
                getEntityManager().getCriteriaBuilder().createQuery();
        cq.select(cq.from(entityClass));
        return getEntityManager().createQuery(cq).getResultList();
    }

    /**
     * Returns the total number of entities in the database.
     * Used by the REST API count endpoint.
     * @return the count of entities
     */
    public int count() {
        jakarta.persistence.criteria.CriteriaQuery cq =
                getEntityManager().getCriteriaBuilder().createQuery();
        jakarta.persistence.criteria.Root<T> rt = cq.from(entityClass);
        cq.select(getEntityManager().getCriteriaBuilder().count(rt));
        jakarta.persistence.Query q = getEntityManager().createQuery(cq);
        return ((Long) q.getSingleResult()).intValue();
    }
}
