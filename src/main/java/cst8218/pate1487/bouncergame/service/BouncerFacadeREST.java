/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8218.pate1487.bouncergame.service;

import cst8218.pate1487.bouncergame.Bouncer;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * BouncerFacadeREST is a Stateless Session Bean that exposes a RESTful HTTP API
 * for CRUD operations on Bouncer entities. It extends AbstractFacade<Bouncer> to
 * inherit common database operations, and wraps them with REST endpoints that return
 * appropriate HTTP response codes and JSON/XML representations of Bouncers.
 * 
 * The API supports:
 * - GET requests to retrieve one or all Bouncers
 * - POST requests to create new Bouncers
 * - PUT requests to replace entire Bouncers with update validation
 * - PATCH requests to partially update Bouncers with only non-null fields
 * - DELETE requests to remove Bouncers from the database
 * 
 * All responses include appropriate HTTP status codes (200, 201, 204, 400, 404, 405, 500)
 * to indicate the result of each operation.
 * 
 * @author Rahil28
 */
@Stateless
@Path("cst8218.pate1487.bouncergame.bouncer")
public class BouncerFacadeREST extends AbstractFacade<Bouncer> {

    /**
     * The EntityManager is injected by GlassFish and communicates directly
     * with the database. "bouncerPU" matches the persistence unit in persistence.xml.
     */
    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager em;
    
    /**
     * Returns the EntityManager so the parent AbstractFacade methods can use it.
     * @return 
     */
    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    /**
     * Constructor — tells AbstractFacade to work with the Bouncer entity/table.
     */
    public BouncerFacadeREST() {
        super(Bouncer.class);
    }

    // ==================== REST ENDPOINTS ====================

    /**
     * GET /bouncers
     * Returns all Bouncers currently in the database as a JSON array.
     * Response: 200 OK
     * @return 
     */
    @GET
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    @RolesAllowed({"APIGroup", "Admin"})
    public Response getAllBouncers() {
        List<Bouncer> bouncers = super.findAll();
        return Response.status(Response.Status.OK).entity(bouncers).build();
    }

    /**
     * GET /bouncers/count
     * Returns the number of Bouncers in the database as plain text.
     * Response: 200 OK
     * @return 
     */
    @GET
    @Path("count")
    @Produces(MediaType.TEXT_PLAIN)
    @RolesAllowed({"APIGroup", "Admin"})
    public Response countBouncers() {
        return Response.status(Response.Status.OK).entity(super.count()).build();
    }

    /**
     * GET /bouncers/{id}
     * Returns the Bouncer with the matching ID.
     * Response: 200 OK if found, 404 Not Found if no bouncer has that ID.
     *
     * @param id the ID of the Bouncer to retrieve (from the URL)
     * @return 
     */
    @GET
    @Path("{id}")
    @Produces({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    @RolesAllowed({"APIGroup", "Admin"})
    public Response find(@PathParam("id") Long id) {
        Bouncer bouncer = super.find(id);
        if (bouncer == null) {
            // No bouncer with that ID was found in the database
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Error: No Bouncer found with id " + id).build();
        }
        return Response.status(Response.Status.OK).entity(bouncer).build();
    }

    /**
     * POST /bouncers
     * Creates a new Bouncer from the JSON in the request body.
     *
     * Rules:
     * - If the body includes a non-null id, it is a 400 Bad Request.
     *   The database must assign the ID automatically.
     * - If id is null, the Bouncer is saved and returned with its new generated ID.
     *
     * Response: 201 Created with the new Bouncer in the body.
     *
     * @param bouncer the Bouncer data sent in the request body
     * @return 
     */
    @POST
    @Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    @RolesAllowed({"APIGroup", "Admin"})
    public Response createBouncer(Bouncer bouncer) {
    if (bouncer.getId() != null) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity("Error: id must be null when creating a new Bouncer").build();
    }
    super.create(bouncer); // calls the parent AbstractFacade create()
    return Response.status(Response.Status.CREATED).entity(bouncer).build();
}

    /**
     * PUT /bouncers/{id}
     * Completely replaces the Bouncer with the given ID using the data in the request body.
     * Fields not provided in the body will use default values.
     *
     * Rules:
     * - If the ID in the URL doesn't exist in the database: 404 Not Found
     * - If the body has an id that doesn't match the URL id: 400 Bad Request
     * - Otherwise: replace the bouncer and return 200 OK
     *
     * @param id     the ID of the Bouncer to replace (from the URL)
     * @param entity the new Bouncer data (from the request body)
     * @return 
     */
    @PUT
    @Path("{id}")
    @Consumes({MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
    @RolesAllowed({"APIGroup", "Admin"})
    public Response edit(@PathParam("id") Long id, Bouncer entity) {
        // Check if the bouncer with this ID exists
        Bouncer existing = super.find(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Error: No Bouncer found with id " + id).build();
        }
        // If body has an id and it doesn't match the URL id, reject it
        if (entity.getId() != null && !entity.getId().equals(id)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error: id in body doesn't match id in URL").build();
        }
        // Set the correct ID and save the replacement
        entity.setId(id);
        super.edit(entity);
        return Response.status(Response.Status.OK).entity(entity).build();
    }

    /**
     * PUT /bouncers  (on the entire collection — root resource)
     * This is NOT ALLOWED. You cannot PUT to replace the entire Bouncer table.
     * Response: 405 Method Not Allowed
     * @return 
     */
    @PUT
    @RolesAllowed({"APIGroup", "Admin"})
    public Response editAll() {
        return Response.status(Response.Status.METHOD_NOT_ALLOWED)
                .entity("Error: PUT on the entire Bouncer collection is not allowed").build();
    }

    /**
     * PATCH /bouncers/{id}
     * Partially updates an existing Bouncer. Only the non-null fields from the
     * request body are applied — existing values are kept for any null fields.
     *
     * Rules:
     * - If the ID doesn't exist: 404 Not Found
     * - If the body has an id that doesn't match the URL id: 400 Bad Request
     * - Otherwise: apply partial update and return 200 OK
     *
     * @param id     the ID of the Bouncer to update (from the URL)
     * @param entity the partial Bouncer data (from the request body)
     * @return 
     */
    @PATCH
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"APIGroup", "Admin"})
    public Response patch(@PathParam("id") Long id, Bouncer entity) {
        // Check if the bouncer with this ID exists
        Bouncer existing = super.find(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Error: No Bouncer found with id " + id).build();
        }
        // If body has an id and it doesn't match the URL id, reject it
        if (entity.getId() != null && !entity.getId().equals(id)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error: id in body doesn't match id in URL").build();
        }
        // Only overwrite the fields that are non-null in the incoming data
        existing.updateNonNullFields(entity);
        super.edit(existing);
        return Response.status(Response.Status.OK).entity(existing).build();
    }

    /**
     * DELETE /bouncers/{id}
     * Deletes the Bouncer with the given ID from the database.
     * Response: 204 No Content if deleted, 404 Not Found if it doesn't exist.
     *
     * @param id the ID of the Bouncer to delete (from the URL)
     * @return 
     */
    @DELETE
    @Path("{id}")
    @RolesAllowed({"APIGroup", "Admin"})
    public Response remove(@PathParam("id") Long id) {
        Bouncer existing = super.find(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Error: No Bouncer found with id " + id).build();
        }
        super.remove(existing);
        // 204 = success, nothing to return in the body
        return Response.status(Response.Status.NO_CONTENT).build();
    }

    /**
     * GET /bouncers/{from}/{to}
     * Returns a range of Bouncers between two index positions.
     * Useful for paginating large lists.
     * Response: 200 OK
     *
     * @param from start index
     * @param to   end index
     * @return 
     */
    @GET
    @Path("{from}/{to}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"APIGroup", "Admin"})
    public Response findRange(@PathParam("from") Integer from, @PathParam("to") Integer to) {
        List<Bouncer> bouncers = super.findRange(new int[]{from, to});
        return Response.status(Response.Status.OK).entity(bouncers).build();
    }
}