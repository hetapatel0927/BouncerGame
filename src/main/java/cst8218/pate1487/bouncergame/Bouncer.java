package cst8218.pate1487.bouncergame;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Bouncer is a JPA Entity that represents a ball-like sprite in the bouncer game.
 * Each Bouncer has a position (x, y), a size, and independent x/y speeds.
 * Bouncers bounce off all walls and can move diagonally, vertically, or horizontally.
 * 
 * The timeStep() method advances each Bouncer's physics by one time unit (one second).
 * Instances of this class are stored in and retrieved from the database via JPA.
 * 
 * @author Rahil28
 */
@Entity
@Table(name = "bouncer")
public class Bouncer implements Serializable {

    // ── Constants ──────────────────────────────────────────────────────────────
    public static final int INITIAL_SIZE   = 20;       // default size in pixels
    public static final int FRAME_WIDTH    = 800;      // right boundary for x
    public static final int FRAME_HEIGHT   = 600;      // bottom wall y value
    public static final int MAX_SPEED      = 1600;     // max absolute speed on each axis
    public static final int START_SPEED    = 600;      // random spawn speed magnitude upper bound

    // ── Primary Key ────────────────────────────────────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Fields ─────────────────────────────────────────────────────────────────

    /** Size of the bouncer in pixels. Defaults to INITIAL_SIZE. */
    @Column(nullable = false)
    private Integer size = INITIAL_SIZE;

    /** Horizontal position (0 to FRAME_WIDTH). */
    @Column(nullable = false)
    private Integer x = 0;

    /** Vertical position (0 to FRAME_HEIGHT). */
    @Column(nullable = false)
    private Integer y = 0;

    /** Horizontal speed in pixels/frame (-MAX_SPEED to MAX_SPEED). */
    @Column(nullable = false)
    private Integer xSpeed = 0;

    /** Vertical speed in pixels/frame (-MAX_SPEED to MAX_SPEED). */
    @Column(nullable = false)
    private Integer ySpeed = 0;

    // ── Game Logic ─────────────────────────────────────────────────────────────

    /**
     * Advances the bouncer's position and speed by one time step.
    * This method simulates 2D motion and bouncing off all four walls.
     * Called once every second by the AdvanceTime singleton via @Schedule.
     * 
     * Physics behavior:
     * - The bouncer moves by updating x and y with current x/y speeds
     * - Bouncers bounce elastically off all walls by reversing the touched axis speed
     * - If both speeds are zero/unset, a random direction is assigned automatically
     * - Speed is clamped to [-MAX_SPEED, MAX_SPEED] on both axes
     */
    public void timeStep() {
        if (x == null) {
            x = 0;
        }
        if (y == null) {
            y = 0;
        }
        if (xSpeed == null) {
            xSpeed = 0;
        }
        if (ySpeed == null) {
            ySpeed = 0;
        }

        xSpeed = clampSpeed(xSpeed);
        ySpeed = clampSpeed(ySpeed);
        ensureRandomDirectionIfStill();

        // Move in 2D.
        x += xSpeed;
        y += ySpeed;

        // Bounce on left/right walls.
        if (x >= FRAME_WIDTH && xSpeed > 0) {
            x = FRAME_WIDTH;
            xSpeed = -xSpeed;
        } else if (x <= 0 && xSpeed < 0) {
            x = 0;
            xSpeed = -xSpeed;
        }

        // Bounce on top/bottom walls.
        if (y >= FRAME_HEIGHT && ySpeed > 0) {
            y = FRAME_HEIGHT;
            ySpeed = -ySpeed;
        } else if (y <= 0 && ySpeed < 0) {
            y = 0;
            ySpeed = -ySpeed;
        }
    }

    /** Clamps ySpeed within [-MAX_SPEED, MAX_SPEED]. */
    private Integer clampSpeed(Integer speed) {
        return Math.max(-MAX_SPEED, Math.min(MAX_SPEED, speed));
    }

    private void ensureRandomDirectionIfStill() {
        if (xSpeed != 0 || ySpeed != 0) {
            return;
        }

        int mode = ThreadLocalRandom.current().nextInt(3);
        if (mode == 0) {
            // Vertical
            xSpeed = 0;
            ySpeed = randomNonZeroSpeed();
        } else if (mode == 1) {
            // Horizontal
            xSpeed = randomNonZeroSpeed();
            ySpeed = 0;
        } else {
            // Diagonal
            xSpeed = randomNonZeroSpeed();
            ySpeed = randomNonZeroSpeed();
        }
    }

    private int randomNonZeroSpeed() {
        int speed = 0;
        while (speed == 0) {
            speed = ThreadLocalRandom.current().nextInt(-START_SPEED, START_SPEED + 1);
        }
        return speed;
    }

    // ── Constructors ───────────────────────────────────────────────────────────

    public Bouncer() {}

    public Bouncer(Integer x, Integer y, Integer ySpeed) {
        this.x      = x;
        this.y      = y;
        this.xSpeed = 0;
        this.ySpeed = ySpeed;
        this.size   = INITIAL_SIZE;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public Long getId()               { return id; }
    public void setId(Long id)        { this.id = id; }

    public Integer getSize()          { return size; }
    public void setSize(Integer size) { this.size = size; }

    public Integer getX()             { return x; }
    public void setX(Integer x)       { this.x = x; }

    public Integer getY()             { return y; }
    public void setY(Integer y)       { this.y = y; }

    public Integer getxSpeed()            { return xSpeed; }
    public void setxSpeed(Integer xSpeed) { this.xSpeed = xSpeed; }

    public Integer getySpeed()            { return ySpeed; }
    public void setySpeed(Integer ySpeed) { this.ySpeed = ySpeed; }

    // ── toString ───────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Bouncer{id=" + id + ", size=" + size +
             ", x=" + x + ", y=" + y + ", xSpeed=" + xSpeed + ", ySpeed=" + ySpeed + "}";
    }

    /**
     * Updates only the non-null fields from the provided Bouncer entity.
     * Used by the REST API PATCH endpoint to perform partial updates.
     * Only overwrites fields that are explicitly provided (non-null) in the incoming entity.
     * The id field is NOT updated even if provided.
     *
     * Since all fields are now Integer wrappers, we can check for null to determine
     * if they were explicitly provided in the request.
     *
     * @param entity the partial Bouncer data with non-null fields to apply
     */
    public void updateNonNullFields(Bouncer entity) {
        // Update size if non-null was provided
        if (entity.size != null) {
            this.size = entity.size;
        }
        // Update x if non-null was provided
        if (entity.x != null) {
            this.x = entity.x;
        }
        // Update y if non-null was provided
        if (entity.y != null) {
            this.y = entity.y;
        }
        // Update xSpeed if non-null was provided
        if (entity.xSpeed != null) {
            this.xSpeed = entity.xSpeed;
        }
        // Update ySpeed if non-null was provided
        if (entity.ySpeed != null) {
            this.ySpeed = entity.ySpeed;
        }
    }
}