/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8218.pate1487.bouncergame.service;

import jakarta.persistence.EntityManager;
import java.util.List;

/**
 * AbstractFacade is a generic base class providing common database operations
 * for use by the RESTful API layer. It encapsulates JPA operations for
 * Create, Read, Update, Delete, and counting entities of any type.
 * 
 * Subclasses like BouncerFacadeREST extend this facade and specify the entity type,
 * enabling code reuse and reducing boilerplate in the REST service layer.
 * 
 * @param <T> The type of entity this facade manages (e.g., Bouncer)
 * @author Rahil28
 */
public abstract class AbstractFacade<T> {

    /** Stores the class type of the entity so JPA knows which table to work with */
    private final Class<T> entityClass;

    /**
     * Constructor — stores the entity class type.
     * @param entityClass the Class object of the entity (e.g., Bouncer.class)
     */
    public AbstractFacade(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    /**
     * Returns the EntityManager used to communicate with the database.
     * Subclasses must implement this using @PersistenceContext injection.
     * @return 
     */
    protected abstract EntityManager getEntityManager();

    /**
     * Saves a new entity instance to the database.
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
     * Returns null if no entity with that ID exists.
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
        jakarta.persistence.criteria.CriteriaQuery cq = getEntityManager().getCriteriaBuilder().createQuery();
        cq.select(cq.from(entityClass));
        return getEntityManager().createQuery(cq).getResultList();
    }

    /**
     * Returns a subset of entities between two index positions (for pagination).
     * @param range int array where [0] is start index and [1] is end index
     * @return a list of entities in that range
     */
    public List<T> findRange(int[] range) {
        jakarta.persistence.criteria.CriteriaQuery cq = getEntityManager().getCriteriaBuilder().createQuery();
        cq.select(cq.from(entityClass));
        jakarta.persistence.Query q = getEntityManager().createQuery(cq);
        q.setMaxResults(range[1] - range[0] + 1);
        q.setFirstResult(range[0]);
        return q.getResultList();
    }

    /**
     * Returns the total number of entities stored in the database.
     * Used by the REST API count endpoint.
     * @return the count of entities
     */
    public int count() {
        jakarta.persistence.criteria.CriteriaQuery cq = getEntityManager().getCriteriaBuilder().createQuery();
        jakarta.persistence.criteria.Root<T> rt = cq.from(entityClass);
        cq.select(getEntityManager().getCriteriaBuilder().count(rt));
        jakarta.persistence.Query q = getEntityManager().createQuery(cq);
        return ((Long) q.getSingleResult()).intValue();
    }
}