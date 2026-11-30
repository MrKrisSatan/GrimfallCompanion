package com.mrkrissatan.grimfallcompanion;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ControllerMathTest {
    private static final float EPSILON = 0.0001f;

    @Test
    public void centreAndValuesInsideDeadzoneReturnZero() {
        float[] centre = ControllerMath.applyRadialDeadzone(0.0f, 0.0f, 0.18f);
        float[] inside = ControllerMath.applyRadialDeadzone(0.10f, 0.05f, 0.18f);

        assertEquals(0.0f, centre[0], EPSILON);
        assertEquals(0.0f, centre[1], EPSILON);
        assertEquals(0.0f, inside[0], EPSILON);
        assertEquals(0.0f, inside[1], EPSILON);
    }

    @Test
    public void radialDeadzoneRescalesFullDeflectionToOne() {
        float[] right = ControllerMath.applyRadialDeadzone(1.0f, 0.0f, 0.18f);
        float[] up = ControllerMath.applyRadialDeadzone(0.0f, -1.0f, 0.18f);

        assertEquals(1.0f, right[0], EPSILON);
        assertEquals(0.0f, right[1], EPSILON);
        assertEquals(0.0f, up[0], EPSILON);
        assertEquals(-1.0f, up[1], EPSILON);
    }

    @Test
    public void diagonalOutputNeverExceedsUnitCircle() {
        float[] diagonal = ControllerMath.applyRadialDeadzone(1.0f, 1.0f, 0.18f);
        float magnitude = (float) Math.sqrt(
                diagonal[0] * diagonal[0] + diagonal[1] * diagonal[1]
        );

        assertEquals(1.0f, magnitude, EPSILON);
        assertTrue(diagonal[0] > 0.0f);
        assertTrue(diagonal[1] > 0.0f);
    }

    @Test
    public void nonStandardStickRangeIsNormalised() {
        assertEquals(
                0.0f,
                ControllerMath.normaliseAxis(512.0f, 0.0f, 1024.0f, 0.0f),
                EPSILON
        );
        assertEquals(
                -1.0f,
                ControllerMath.normaliseAxis(0.0f, 0.0f, 1024.0f, 0.0f),
                EPSILON
        );
        assertEquals(
                1.0f,
                ControllerMath.normaliseAxis(1024.0f, 0.0f, 1024.0f, 0.0f),
                EPSILON
        );
    }

    @Test
    public void hardwareFlatZoneSuppressesDriftWithoutStackingDeadzones() {
        assertEquals(
                0.0f,
                ControllerMath.normaliseAxis(0.05f, -1.0f, 1.0f, 0.10f),
                EPSILON
        );
        assertEquals(
                0.55f,
                ControllerMath.normaliseAxis(0.55f, -1.0f, 1.0f, 0.10f),
                EPSILON
        );
        assertEquals(
                -0.55f,
                ControllerMath.normaliseAxis(-0.55f, -1.0f, 1.0f, 0.10f),
                EPSILON
        );
    }

    @Test
    public void triggerRangeIsNormalisedToZeroThroughOne() {
        assertEquals(
                0.0f,
                ControllerMath.normaliseTrigger(-1.0f, -1.0f, 1.0f),
                EPSILON
        );
        assertEquals(
                0.5f,
                ControllerMath.normaliseTrigger(0.0f, -1.0f, 1.0f),
                EPSILON
        );
        assertEquals(
                1.0f,
                ControllerMath.normaliseTrigger(1.0f, -1.0f, 1.0f),
                EPSILON
        );
    }

    @Test
    public void responseCurveIsLinearAtOneAndSymmetricOtherwise() {
        assertEquals(
                -0.5f,
                ControllerMath.applyResponseCurve(-0.5f, 1.0f),
                EPSILON
        );
        assertEquals(
                0.25f,
                ControllerMath.applyResponseCurve(0.5f, 2.0f),
                EPSILON
        );
    }

    @Test
    public void invalidAndOutOfRangeValuesAreSafelyClamped() {
        assertEquals(1.0f, ControllerMath.clamp(4.0f, -1.0f, 1.0f), EPSILON);
        assertEquals(-1.0f, ControllerMath.clamp(-4.0f, -1.0f, 1.0f), EPSILON);
        assertEquals(0.0f, ControllerMath.clamp(Float.NaN, -1.0f, 1.0f), EPSILON);
    }
}
