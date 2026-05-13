/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8218.pate1487.bouncergame.game;

import cst8218.pate1487.bouncergame.Bouncer;
import jakarta.ejb.*;
import java.util.List;  

/**
 * AdvanceTime is a Singleton Session Bean that drives the Bouncer Game simulation.
 * It starts automatically when the app is deployed (@Startup) and runs a scheduled
 * method every second to advance each Bouncer's physics by one time step.
 *
 * @Singleton — only one instance of this bean exists in the whole application.
 * @Startup   — starts automatically when the application is deployed to GlassFish.
 * @author Rahil28
 */
@Singleton
@Startup
public class AdvanceTime {

    /**
     * BouncerFacade is injected so we can read and write
     * Bouncer data from/to the database each second.
     */
    @EJB
    private BouncerFacade bouncerFacade;

    /**
     * This method runs automatically once every second, triggered by the EJB timer service.
     * @Schedule defines WHEN to run: every second (*) of every minute (*) of every hour (*).
     * persistent=false means the timer resets on server restart (not stored in the database).
     *
     * Each second it:
     * 1. Gets all Bouncers from the database
     * 2. Calls timeStep() on each to apply gravity and bouncing
     * 3. Saves the updated positions back to the database
     */
    @Schedule(hour = "*", minute = "*", second = "*", persistent = false)
    public void simulateTimeStep() {
        // Retrieve all bouncers currently in the database
        List<Bouncer> bouncers = bouncerFacade.findAll();

        // Update each bouncer's physics and save changes
        for (Bouncer bouncer : bouncers) {
            bouncer.timeStep();           // Apply gravity and wall bouncing
            bouncerFacade.edit(bouncer);  // Save updated position to database
        }
    }
}
