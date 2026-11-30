package com.mrkrissatan.grimfallcompanion;

/**
 * Pure input maths shared by the browser controller and its JVM tests.
 * Android stick axes are normalised before radial shaping so different
 * controller axis ranges and hardware flat zones are handled consistently.
 */
public final class ControllerMath {
    private ControllerMath() { }

    public static float clamp(float value, float min, float max) {
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            return 0.0f;
        }
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Converts a device axis range to -1..1, then removes the hardware flat
     * zone and rescales the remaining travel to preserve full output.
     */
    public static float normaliseAxis(
            float raw,
            float min,
            float max,
            float flat
    ) {
        if (Float.isNaN(min) || Float.isNaN(max)
                || Float.isInfinite(min) || Float.isInfinite(max)
                || max <= min) {
            return clamp(raw, -1.0f, 1.0f);
        }

        float halfRange = (max - min) / 2.0f;
        if (halfRange <= 0.0f) {
            return 0.0f;
        }

        float centre = min + halfRange;
        float value = clamp((raw - centre) / halfRange, -1.0f, 1.0f);
        float flatNormalised = clamp(Math.abs(flat) / halfRange, 0.0f, 0.95f);
        float magnitude = Math.abs(value);

        if (magnitude <= flatNormalised) {
            return 0.0f;
        }

        float scaled = (magnitude - flatNormalised) / (1.0f - flatNormalised);
        return Math.copySign(clamp(scaled, 0.0f, 1.0f), value);
    }

    /** Converts an analogue trigger's device range to the standard 0..1 range. */
    public static float normaliseTrigger(float raw, float min, float max) {
        if (Float.isNaN(min) || Float.isNaN(max)
                || Float.isInfinite(min) || Float.isInfinite(max)
                || max <= min) {
            return clamp(raw, 0.0f, 1.0f);
        }
        return clamp((raw - min) / (max - min), 0.0f, 1.0f);
    }

    /**
     * Applies a radial deadzone. Direction is preserved and the remaining
     * stick travel is rescaled from zero to full deflection.
     */
    public static float[] applyRadialDeadzone(
            float x,
            float y,
            float deadzone
    ) {
        float safeX = clamp(x, -1.0f, 1.0f);
        float safeY = clamp(y, -1.0f, 1.0f);
        float threshold = clamp(deadzone, 0.0f, 0.95f);
        float magnitude = (float) Math.sqrt(
                safeX * safeX + safeY * safeY
        );

        if (magnitude <= threshold || magnitude <= 0.000001f) {
            return new float[]{0.0f, 0.0f};
        }

        float scaled = Math.min(
                1.0f,
                (magnitude - threshold) / (1.0f - threshold)
        );
        float factor = scaled / magnitude;
        return new float[]{safeX * factor, safeY * factor};
    }

    /** Applies a symmetric power curve; exponent 1.0 is linear. */
    public static float applyResponseCurve(float value, float exponent) {
        float safeValue = clamp(value, -1.0f, 1.0f);
        float safeExponent = clamp(exponent, 0.25f, 4.0f);
        return Math.copySign(
                (float) Math.pow(Math.abs(safeValue), safeExponent),
                safeValue
        );
    }
}
