package cst8218.pate1487.bouncergame;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Bouncer physics logic.
 */
public class BouncerTimeStepTest {

    @Test
    void timeStepMovesOnBothAxesWhenSpeedsAreSet() {
        Bouncer bouncer = new Bouncer(100, 100, 0);
        bouncer.setxSpeed(3);
        bouncer.setySpeed(-2);
        bouncer.timeStep();

        Assertions.assertEquals(103, bouncer.getX());
        Assertions.assertEquals(98, bouncer.getY());
    }

    @Test
    void timeStepBouncesAtBottom() {
        Bouncer bouncer = new Bouncer(100, Bouncer.FRAME_HEIGHT - 1, 4);
        bouncer.timeStep();

        Assertions.assertEquals(Bouncer.FRAME_HEIGHT, bouncer.getY());
        Assertions.assertEquals(-4, bouncer.getySpeed());
    }

    @Test
    void timeStepBouncesAtTop() {
        Bouncer bouncer = new Bouncer(100, 1, -3);
        bouncer.timeStep();

        Assertions.assertEquals(0, bouncer.getY());
        Assertions.assertEquals(3, bouncer.getySpeed());
    }

    @Test
    void speedIsClampedToMaxSpeedForBothAxes() {
        Bouncer bouncer = new Bouncer(400, 300, Bouncer.MAX_SPEED + 5);
        bouncer.setxSpeed(Bouncer.MAX_SPEED + 5);
        bouncer.timeStep();

        Assertions.assertEquals(Bouncer.MAX_SPEED, Math.abs(bouncer.getxSpeed()));
        Assertions.assertEquals(Bouncer.MAX_SPEED, Math.abs(bouncer.getySpeed()));
    }

    @Test
    void assignsRandomDirectionWhenStill() {
        Bouncer bouncer = new Bouncer(200, 200, 0);
        bouncer.setxSpeed(0);
        bouncer.setySpeed(0);

        bouncer.timeStep();

        Assertions.assertTrue(bouncer.getxSpeed() != 0 || bouncer.getySpeed() != 0);
    }

    @Test
    void timeStepBouncesAtRightWall() {
        Bouncer bouncer = new Bouncer(Bouncer.FRAME_WIDTH - 1, 100, 0);
        bouncer.setxSpeed(5);
        bouncer.setySpeed(0);
        // Set ySpeed non-zero to avoid random direction assignment
        bouncer.setySpeed(1);
        bouncer.setxSpeed(5);
        bouncer.timeStep();

        Assertions.assertEquals(Bouncer.FRAME_WIDTH, bouncer.getX());
        Assertions.assertEquals(-5, bouncer.getxSpeed());
    }

    @Test
    void timeStepBouncesAtLeftWall() {
        Bouncer bouncer = new Bouncer(1, 100, 1);
        bouncer.setxSpeed(-5);
        bouncer.timeStep();

        Assertions.assertEquals(0, bouncer.getX());
        Assertions.assertEquals(5, bouncer.getxSpeed());
    }

    @Test
    void negativeSpeedIsClampedToMinusMaxSpeed() {
        Bouncer bouncer = new Bouncer(400, 300, 1);
        bouncer.setxSpeed(-(Bouncer.MAX_SPEED + 10));
        bouncer.timeStep();

        Assertions.assertEquals(Bouncer.MAX_SPEED, Math.abs(bouncer.getxSpeed()));
    }

    @Test
    void timeStepHandlesNullFields() {
        Bouncer bouncer = new Bouncer();
        bouncer.setX(null);
        bouncer.setY(null);
        bouncer.setxSpeed(null);
        bouncer.setySpeed(null);

        // Should not throw NullPointerException
        Assertions.assertDoesNotThrow(() -> bouncer.timeStep());
        Assertions.assertNotNull(bouncer.getX());
        Assertions.assertNotNull(bouncer.getY());
    }

    @Test
    void multipleTimeStepsMoveBouncerCorrectly() {
        Bouncer bouncer = new Bouncer(100, 100, 0);
        bouncer.setxSpeed(10);
        bouncer.setySpeed(10);

        bouncer.timeStep();
        Assertions.assertEquals(110, bouncer.getX());
        Assertions.assertEquals(110, bouncer.getY());

        bouncer.timeStep();
        Assertions.assertEquals(120, bouncer.getX());
        Assertions.assertEquals(120, bouncer.getY());
    }

    @Test
    void bouncerStaysWithinBoundsAfterManySteps() {
        Bouncer bouncer = new Bouncer(400, 300, 15);
        bouncer.setxSpeed(18);

        for (int i = 0; i < 100; i++) {
            bouncer.timeStep();
            Assertions.assertTrue(bouncer.getX() >= 0 && bouncer.getX() <= Bouncer.FRAME_WIDTH,
                "X out of bounds at step " + i + ": " + bouncer.getX());
            Assertions.assertTrue(bouncer.getY() >= 0 && bouncer.getY() <= Bouncer.FRAME_HEIGHT,
                "Y out of bounds at step " + i + ": " + bouncer.getY());
        }
    }

    @Test
    void updateNonNullFieldsUpdatesAllProvidedFields() {
        Bouncer existing = new Bouncer(10, 20, 3);
        existing.setxSpeed(4);
        existing.setSize(25);

        Bouncer patch = new Bouncer();
        patch.setX(500);
        patch.setY(400);
        patch.setxSpeed(15);
        patch.setySpeed(12);
        patch.setSize(50);

        existing.updateNonNullFields(patch);

        Assertions.assertEquals(500, existing.getX());
        Assertions.assertEquals(400, existing.getY());
        Assertions.assertEquals(15, existing.getxSpeed());
        Assertions.assertEquals(12, existing.getySpeed());
        Assertions.assertEquals(50, existing.getSize());
    }

    @Test
    void updateNonNullFieldsDoesNotChangeIdEvenIfSet() {
        Bouncer existing = new Bouncer(10, 20, 3);
        existing.setId(1L);

        Bouncer patch = new Bouncer();
        patch.setId(999L);
        patch.setX(500);

        existing.updateNonNullFields(patch);

        Assertions.assertEquals(1L, existing.getId());
        Assertions.assertEquals(500, existing.getX());
    }

    @Test
    void constantsHaveExpectedValues() {
        Assertions.assertEquals(20, Bouncer.INITIAL_SIZE);
        Assertions.assertEquals(800, Bouncer.FRAME_WIDTH);
        Assertions.assertEquals(600, Bouncer.FRAME_HEIGHT);
        Assertions.assertEquals(1600, Bouncer.MAX_SPEED);
        Assertions.assertEquals(600, Bouncer.START_SPEED);
    }
}
