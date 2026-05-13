package cst8218.pate1487.bouncergame.resources;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

/**
 * JakartaEE10Resource provides a simple health check endpoint for the application.
 * This is a utility resource that verifies the RESTful API is responding to requests.
 *
 * @author 
 */
@Path("jakartaee10")
public class JakartaEE10Resource {
    
    /**
     * Responds to a GET request with a simple "ping" message.
     * Used to verify that the application and REST API are running.
     * 
     * @return a Response with status 200 OK and body "ping Jakarta EE"
     */
    @GET
    public Response ping(){
        return Response
                .ok("ping Jakarta EE")
                .build();
    }
}
