import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Console driver for the decibel and exponential-decay calculator.
 */
public class Main {
    public static void main(String[] args) {
        DecibelDecayCalculator calculator = new DecibelDecayCalculator();

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                Double choice = readNumber(scanner, "Select an option: ");
                if (choice == null) {
                    break;
                }

                if (choice != Math.rint(choice)) {
                    System.out.printf("Please enter a whole-number menu option.%n%n");
                    continue;
                }

                switch (choice.intValue()) {
                    case 1:
                        calculator = configureDecibels(scanner, calculator);
                        if (calculator == null) {
                            running = false;
                        }
                        break;
                    case 2:
                        running = configureDecay(scanner, calculator);
                        break;
                    case 3:
                        running = runSinglePointCalculation(scanner, calculator);
                        break;
                    case 4:
                        running = printDecayTable(scanner, calculator);
                        break;
                    case 5:
                        runValidationDemo(calculator);
                        break;
                    case 0:
                        running = false;
                        System.out.printf("Exiting the calculator. Goodbye!%n");
                        break;
                    default:
                        System.out.printf("Invalid option. Choose a number from 0 to 5.%n%n");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.printf("%n==============================================%n");
        System.out.printf("   DECIBEL & EXPONENTIAL DECAY CALCULATOR%n");
        System.out.printf("==============================================%n");
        System.out.printf("1: Calculate dB Power & Voltage Gain%n");
        System.out.printf("2: Configure Exponential Decay Parameters%n");
        System.out.printf("3: Run Single-Point Decay Calculation%n");
        System.out.printf("4: Generate Parametric Half-Life Decay Table%n");
        System.out.printf("5: Run Built-in Validation Demo%n");
        System.out.printf("0: Exit%n");
    }

    private static DecibelDecayCalculator configureDecibels(
            Scanner scanner, DecibelDecayCalculator calculator) {
        System.out.printf("%n--- Decibel Gain Inputs --- %n");
        Double p1 = readNumber(scanner, "Reference input power P1 (W): ");
        if (p1 == null) {
            return null;
        }
        Double p2 = readNumber(scanner, "Output power P2 (W): ");
        if (p2 == null) {
            return null;
        }
        Double v1 = readNumber(scanner, "Reference input voltage V1 (V): ");
        if (v1 == null) {
            return null;
        }
        Double v2 = readNumber(scanner, "Output voltage V2 (V): ");
        if (v2 == null) {
            return null;
        }

        DecibelDecayCalculator updatedCalculator = new DecibelDecayCalculator(
                p1, p2, v1, v2,
                calculator.getInitialQuantity(), calculator.getHalfLife());

        double powerDb = updatedCalculator.calculatePowerGainDb();
        double voltageDb = updatedCalculator.calculateVoltageGainDb();

        System.out.printf("%nPower gain:   %10.3f dB (%s)%n",
                powerDb, updatedCalculator.classifyGain(powerDb));
        System.out.printf("Voltage gain: %10.3f dB (%s)%n%n",
                voltageDb, updatedCalculator.classifyGain(voltageDb));
        return updatedCalculator;
    }

    private static boolean configureDecay(
            Scanner scanner, DecibelDecayCalculator calculator) {
        System.out.printf("%n--- Exponential Decay Parameters ---%n");
        Double initialQuantity = readNumber(scanner, "Initial quantity N0: ");
        if (initialQuantity == null) {
            return false;
        }
        Double halfLife = readNumber(scanner, "Half-life duration: ");
        if (halfLife == null) {
            return false;
        }

        calculator.setInitialQuantity(initialQuantity);
        calculator.setHalfLife(halfLife);
        System.out.printf("Decay parameters set: N0 = %.4f, half-life = %.4f time units.%n",
                calculator.getInitialQuantity(), calculator.getHalfLife());
        return true;
    }

    private static boolean runSinglePointCalculation(
            Scanner scanner, DecibelDecayCalculator calculator) {
        Double time = readNumber(scanner, "Elapsed time t: ");
        if (time == null) {
            return false;
        }

        double elapsedTime = time;
        if (elapsedTime < 0.0) {
            System.out.printf("Negative time is treated as 0.0.%n");
            elapsedTime = 0.0;
        }

        double remaining = calculator.calculateRemainingQuantity(elapsedTime);
        double percentRemaining = calculator.calculatePercentRemaining(elapsedTime);
        double halfLives = calculator.calculateHalfLivesElapsed(elapsedTime);

        System.out.printf("%n--- Decay Result ---%n");
        System.out.printf("Time:                 %.4f%n", elapsedTime);
        System.out.printf("Half-lives elapsed:   %.4f%n", halfLives);
        System.out.printf("Remaining quantity:   %.4f%n", remaining);
        System.out.printf("Percent remaining:    %.4f%%%n%n", percentRemaining);
        return true;
    }

    private static boolean printDecayTable(
            Scanner scanner, DecibelDecayCalculator calculator) {
        System.out.printf("%n--- Parametric Half-Life Decay Table ---%n");
        Double startTime = readNumber(scanner, "Start time: ");
        if (startTime == null) {
            return false;
        }
        Double endTime = readNumber(scanner, "End time: ");
        if (endTime == null) {
            return false;
        }
        Double stepSize = readNumber(scanner, "Step size: ");
        if (stepSize == null) {
            return false;
        }

        double[][] samples = calculator.generateParametricSweep(
                startTime, endTime, stepSize);

        System.out.printf("%n");
        System.out.printf("%12s | %18s | %22s | %21s | %20s%n",
                "Time (t)", "Half-Lives Elapsed", "Remaining Amount N(t)",
                "Percent Remaining (%)", "dB Change vs N0");
        System.out.printf("%12s-+-%18s-+-%22s-+-%21s-+-%20s%n",
                "------------", "------------------", "----------------------",
                "---------------------", "--------------------");

        if (samples.length == 0) {
            System.out.printf("%s%n%n", "No samples generated. Check the sweep inputs.");
            return true;
        }

        for (double[] sample : samples) {
            double time = sample[0];
            double remaining = sample[1];
            double halfLives = calculator.calculateHalfLivesElapsed(time);
            double percentRemaining = calculator.calculatePercentRemaining(time);
            double dbChange = calculateAmplitudeDbChange(
                    remaining, calculator.getInitialQuantity());

            System.out.printf("%12.4f | %18.4f | %22.4f | %21.4f | %20.4f%n",
                    time, halfLives, remaining, percentRemaining, dbChange);
        }
        System.out.printf("%n");
        return true;
    }

    /**
     * Calculates the amplitude-equivalent dB change from the initial signal.
     */
    private static double calculateAmplitudeDbChange(
            double remaining, double initialQuantity) {
        return 20.0 * Math.log10(remaining / initialQuantity);
    }

    private static void runValidationDemo(DecibelDecayCalculator calculator) {
        System.out.printf("%n--- Setter Validation Demo ---%n");
        System.out.printf("Passing zero and negative values to each setter:%n");
        calculator.setP1(0.0);
        calculator.setP2(-1.0);
        calculator.setV1(0.0);
        calculator.setV2(-1.0);
        calculator.setInitialQuantity(0.0);
        calculator.setHalfLife(-1.0);

        System.out.printf("Safe values now in use: P1 = %.2f W, P2 = %.2f W, "
                        + "V1 = %.2f V, V2 = %.2f V%n",
                calculator.getP1(), calculator.getP2(),
                calculator.getV1(), calculator.getV2());
        System.out.printf("N0 = %.2f, half-life = %.2f time units.%n%n",
                calculator.getInitialQuantity(), calculator.getHalfLife());
    }

    /**
     * Reads one finite numeric value, retrying after invalid tokens.
     *
     * @return the number entered, or null when input reaches end-of-file
     */
    private static Double readNumber(Scanner scanner, String prompt) {
        while (true) {
            System.out.printf("%s", prompt);
            if (!scanner.hasNext()) {
                return null;
            }

            try {
                double value = scanner.nextDouble();
                scanner.nextLine();
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    System.out.printf("Please enter a finite numeric value.%n");
                    continue;
                }
                return value;
            } catch (InputMismatchException exception) {
                scanner.next();
                if (scanner.hasNextLine()) {
                    scanner.nextLine();
                }
                System.out.printf("Invalid input. Please enter a numeric value.%n");
            }
        }
    }
}
