/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8218.pate1487.bouncergame.game;

import cst8218.pate1487.bouncergame.Bouncer;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * BouncerFacade is a Stateless Session Bean that acts as the middle layer
 * between the presentation/REST layer and the database.
 * It extends AbstractFacade to inherit all standard CRUD operations for Bouncer entities.
 *
 * @Stateless means GlassFish manages this bean with no saved state between calls.
 * @author Rahil28
 */
@Stateless
public class BouncerFacade extends AbstractFacade<Bouncer> {

    /**
     * The EntityManager is injected by the container.
     * It communicates directly with the database.
     * "bouncerPU" matches the persistence unit name in persistence.xml.
     */
    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager em;

    /**
     * Constructor — tells AbstractFacade to work with the Bouncer entity/table.
     */
    public BouncerFacade() {
        super(Bouncer.class);
    }

    /**
     * Returns the EntityManager for use by the parent AbstractFacade methods.
     */
    @Override
    protected EntityManager getEntityManager() {
        return em;
    }
}
