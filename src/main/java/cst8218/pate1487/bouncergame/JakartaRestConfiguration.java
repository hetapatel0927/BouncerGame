package cst8218.pate1487.bouncergame;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * JakartaRestConfiguration configures the Jakarta RESTful Web Services (JAX-RS)
 * for the Bouncer Game application.
 * 
 * The @ApplicationPath annotation specifies that all REST resources are mounted
 * at the "resources" path relative to the application root. For example, a resource
 * at @Path("bouncers") would be accessible at http://localhost:8080/bouncer-app/resources/bouncers
 * 
 * @author Juneau
 */
@ApplicationPath("resources")
public class JakartaRestConfiguration extends Application {
    
}
