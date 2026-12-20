/**
 * Stores engineering inputs and calculates logarithmic gain and exponential decay.
 *
 * <p>This domain class has no console input dependency. Invalid setter values are
 * reported to the console and replaced with the field's safe default.</p>
 */
public class DecibelDecayCalculator {
    private double p1;
    private double p2;
    private double v1;
    private double v2;
    private double initialQuantity;
    private double halfLife;

    /**
     * Creates a calculator with sensible positive engineering defaults.
     */
    public DecibelDecayCalculator() {
        setP1(1.0);
        setP2(10.0);
        setV1(1.0);
        setV2(10.0);
        setInitialQuantity(100.0);
        setHalfLife(5.0);
    }

    /**
     * Creates a calculator with the supplied values.
     *
     * <p>Every value is passed through its validated setter; an invalid value is
     * reported and replaced with that field's safe default.</p>
     *
     * @param p1 reference input power in Watts
     * @param p2 output power in Watts
     * @param v1 reference input voltage in Volts
     * @param v2 output voltage in Volts
     * @param initialQuantity initial amount or signal amplitude
     * @param halfLife duration for the quantity to decay to one half
     */
    public DecibelDecayCalculator(
            double p1,
            double p2,
            double v1,
            double v2,
            double initialQuantity,
            double halfLife) {
        setP1(p1);
        setP2(p2);
        setV1(v1);
        setV2(v2);
        setInitialQuantity(initialQuantity);
        setHalfLife(halfLife);
    }

    /** @return reference input power in Watts */
    public double getP1() {
        return p1;
    }

    /**
     * Sets reference input power. Non-positive or non-finite values use 1.0 W.
     *
     * @param p1 reference input power in Watts
     */
    public void setP1(double p1) {
        this.p1 = validatedPositive(p1, 1.0, "p1 (reference input power)");
    }

    /** @return output power in Watts */
    public double getP2() {
        return p2;
    }

    /**
     * Sets output power. Non-positive or non-finite values use 10.0 W.
     *
     * @param p2 output power in Watts
     */
    public void setP2(double p2) {
        this.p2 = validatedPositive(p2, 10.0, "p2 (output power)");
    }

    /** @return reference input voltage in Volts */
    public double getV1() {
        return v1;
    }

    /**
     * Sets reference input voltage. Non-positive or non-finite values use 1.0 V.
     *
     * @param v1 reference input voltage in Volts
     */
    public void setV1(double v1) {
        this.v1 = validatedPositive(v1, 1.0, "v1 (reference input voltage)");
    }

    /** @return output voltage in Volts */
    public double getV2() {
        return v2;
    }

    /**
     * Sets output voltage. Non-positive or non-finite values use 10.0 V.
     *
     * @param v2 output voltage in Volts
     */
    public void setV2(double v2) {
        this.v2 = validatedPositive(v2, 10.0, "v2 (output voltage)");
    }

    /** @return initial amount or signal amplitude */
    public double getInitialQuantity() {
        return initialQuantity;
    }

    /**
     * Sets the initial amount. Non-positive or non-finite values use 100.0.
     *
     * @param initialQuantity initial amount or signal amplitude
     */
    public void setInitialQuantity(double initialQuantity) {
        this.initialQuantity = validatedPositive(
                initialQuantity, 100.0, "initialQuantity");
    }

    /** @return half-life duration in the chosen time units */
    public double getHalfLife() {
        return halfLife;
    }

    /**
     * Sets half-life. Non-positive or non-finite values use 5.0 time units.
     *
     * @param halfLife duration for the quantity to decay to one half
     */
    public void setHalfLife(double halfLife) {
        this.halfLife = validatedPositive(halfLife, 5.0, "halfLife");
    }

    /**
     * Calculates power gain or loss in decibels.
     *
     * <p>For power ratios, dB = 10 log10(P2 / P1). Both powers must use the
     * same unit, so their ratio is dimensionless.</p>
     *
     * @return power gain in dB; a negative result represents attenuation
     */
    public double calculatePowerGainDb() {
        return 10.0 * Math.log10(p2 / p1);
    }

    /**
     * Calculates voltage gain or loss in decibels.
     *
     * <p>For voltage ratios, dB = 20 log10(V2 / V1). The factor of 20 accounts
     * for power being proportional to the square of voltage under the same
     * impedance conditions.</p>
     *
     * @return voltage gain in dB; a negative result represents attenuation
     */
    public double calculateVoltageGainDb() {
        return 20.0 * Math.log10(v2 / v1);
    }

    /**
     * Calculates the exponential decay constant.
     *
     * <p>For half-life t_1/2, lambda = ln(2) / t_1/2, in inverse time units.</p>
     *
     * @return decay constant in inverse time units
     */
    public double calculateDecayConstant() {
        return Math.log(2.0) / halfLife;
    }

    /**
     * Calculates the amount remaining after the specified elapsed time.
     *
     * <p>The half-life form of exponential decay is N(t) = N0(0.5)^(t/t_1/2).
     * Negative time is clamped to zero, returning the initial quantity.</p>
     *
     * @param time elapsed time in the same units as halfLife
     * @return remaining quantity, or the initial quantity for negative time
     */
    public double calculateRemainingQuantity(double time) {
        if (Double.isNaN(time) || Double.isInfinite(time)) {
            System.out.println("Error: time must be a finite number; using 0.0.");
            time = 0.0;
        } else if (time < 0.0) {
            System.out.println("Error: time cannot be negative; using 0.0.");
            time = 0.0;
        }

        return initialQuantity * Math.pow(0.5, time / halfLife);
    }

    /**
     * Calculates the percentage of the initial quantity that remains.
     *
     * <p>Percent remaining = (N(t) / N0) * 100.</p>
     *
     * @param time elapsed time in the same units as halfLife
     * @return percentage remaining
     */
    public double calculatePercentRemaining(double time) {
        return (calculateRemainingQuantity(time) / initialQuantity) * 100.0;
    }

    /**
     * Calculates elapsed time as a number of half-life periods.
     *
     * <p>Half-lives elapsed = time / t_1/2.</p>
     *
     * @param time elapsed time in the same units as halfLife
     * @return number of half-lives elapsed, or zero for negative/non-finite time
     */
    public double calculateHalfLivesElapsed(double time) {
        if (Double.isNaN(time) || Double.isInfinite(time)) {
            System.out.println("Error: time must be a finite number; using 0.0.");
            return 0.0;
        }
        if (time < 0.0) {
            System.out.println("Error: time cannot be negative; using 0.0.");
            return 0.0;
        }
        return time / halfLife;
    }

    /**
     * Classifies a decibel value as gain, attenuation, or unity.
     *
     * @param dbValue decibel value to classify
     * @return "Gain", "Loss (Attenuation)", or "Unity (0 dB)"
     */
    public String classifyGain(double dbValue) {
        if (Double.isNaN(dbValue)) {
            throw new IllegalArgumentException("dbValue must not be NaN.");
        }
        if (dbValue > 0.0) {
            return "Gain";
        }
        if (dbValue < 0.0) {
            return "Loss (Attenuation)";
        }
        return "Unity (0 dB)";
    }

    /**
     * Generates a decay sweep with rows of [time, remaining quantity].
     *
     * <p>Samples start at startTime, increase by stepSize, and stop at the last
     * value not greater than endTime. For each row, the quantity follows
     * N(t) = N0(0.5)^(t/t_1/2).</p>
     *
     * @param startTime first time sample; must be finite and non-negative
     * @param endTime maximum time sample; must be finite and at least startTime
     * @param stepSize positive finite interval between samples
     * @return two-column array containing time and remaining quantity, or an
     *         empty array if the sweep parameters are invalid or exceed 1,000,000
     *         samples
     */
    public double[][] generateParametricSweep(
            double startTime, double endTime, double stepSize) {
        if (!isFinite(startTime) || !isFinite(endTime) || !isFinite(stepSize)
                || startTime < 0.0 || endTime < startTime || stepSize <= 0.0) {
            System.out.println(
                    "Error: sweep requires finite times with 0 <= startTime <= endTime "
                            + "and a positive stepSize.");
            return new double[0][2];
        }

        double sampleCount = Math.floor((endTime - startTime) / stepSize) + 1.0;
        if (sampleCount > 1_000_000.0) {
            System.out.println(
                    "Error: sweep exceeds the maximum of 1,000,000 samples.");
            return new double[0][2];
        }

        int numberOfSamples = (int) sampleCount;
        double[][] sweep = new double[numberOfSamples][2];
        for (int i = 0; i < numberOfSamples; i++) {
            double time = startTime + i * stepSize;
            sweep[i][0] = time;
            sweep[i][1] = calculateRemainingQuantity(time);
        }
        return sweep;
    }

    private double validatedPositive(double value, double fallback, String name) {
        if (!isFinite(value) || value <= 0.0) {
            System.out.println(
                    "Error: " + name + " must be finite and positive; using "
                            + fallback + ".");
            return fallback;
        }
        return value;
    }

    private boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }
}
