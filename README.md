# Logarithmic Decibel (dB) & Exponential Decay Calculator

**Author:** Ethan Bradlei Gamutin  
**Course:** CpE/ECE — Programming Logic and Design

## Overview

This Java console application calculates logarithmic decibel gain or loss and exponential decay. It supports:

- Power gain or attenuation using a power ratio
- Voltage gain or attenuation using a voltage ratio
- The exponential decay constant
- Remaining quantity and percentage remaining after a given time
- Half-lives elapsed
- A parametric sweep that prints a decay table
- Validation of invalid numeric inputs

## Engineering Formulas

### Power Gain in Decibels

\[
G_{P,dB}=10\log_{10}\left(\frac{P_2}{P_1}\right)
\]

`P1` is the reference input power and `P2` is the output power. Both values must use the same unit. A positive result indicates gain, a negative result indicates attenuation, and 0 dB indicates unity.

Example: \(P_2/P_1=100/1\) gives \(10\log_{10}(100)=20\) dB.

### Voltage Gain in Decibels

\[
G_{V,dB}=20\log_{10}\left(\frac{V_2}{V_1}\right)
\]

`V1` is the reference input voltage and `V2` is the output voltage. The factor of 20 is used because power is proportional to the square of voltage when impedance conditions are unchanged.

### Exponential Decay

\[
N(t)=N_0\left(0.5\right)^{t/t_{1/2}}
\]

- `N0` is the initial quantity
- `N(t)` is the quantity remaining at time `t`
- `t_1/2` is the half-life
- \(t/t_{1/2}\) is the number of half-lives elapsed

The decay constant is:

\[
\lambda=\frac{\ln(2)}{t_{1/2}}
\]

An equivalent exponential form is \(N(t)=N_0e^{-\lambda t}\). At \(t=t_{1/2}\), the remaining quantity is \(N_0/2\), or 50 percent of the initial quantity.

The amplitude dB change shown in the sweep is:

\[
\Delta dB=20\log_{10}\left(\frac{N(t)}{N_0}\right)
\]

## OOP Architecture

The project separates the engineering model from the console interface:

- `DecibelDecayCalculator.java` is the domain/calculation class. It stores `P1`, `P2`, `V1`, `V2`, the initial quantity, and the half-life in private fields.
- Public getters and setters provide controlled access to each value. This encapsulates the data and keeps validation in one place.
- Setters reject non-finite or non-positive engineering values and replace them with safe defaults. An invalid time is handled separately: negative or non-finite elapsed time is treated as zero.
- Calculation methods implement power dB, voltage dB, decay constant, remaining quantity, percentage remaining, half-lives elapsed, gain classification, and the parametric sweep.
- `generateParametricSweep(startTime, endTime, stepSize)` creates a two-column array containing each time and its corresponding remaining quantity. It validates sweep bounds and limits output to 1,000,000 samples.
- `Main.java` is the console/presentation class. It owns the menu, prompts, input parsing, result formatting, and menu-loop flow.
- `Main.java` calls `DecibelDecayCalculator` methods instead of embedding engineering calculations in console code. This separation makes the calculation logic reusable and easier to test.

## How to Compile and Run

Open a terminal in the project directory.

### Compile

```powershell
javac Main.java DecibelDecayCalculator.java
```

### Run

```powershell
java Main
```

The program displays a menu with options for decibel calculations, decay configuration, single-point decay, parametric decay sweep, validation demo, and exit.

## Manual Verification and Test Cases

Representative results can be checked directly:

| Calculation | Expected Result |
|---|---:|
| \(10\log_{10}(100/1)\) | 20 dB |
| \(20\log_{10}(10/1)\) | 20 dB |
| Decay at \(t=t_{1/2}\) | \(N(t)=N_0/2=50\%\) |
| Decay at \(t=0\) | \(N(t)=N_0=100\%\) |

For example, if `P1 = 1 W` and `P2 = 100 W`, the power gain should be 20 dB. If `V1 = 1 V` and `V2 = 10 V`, the voltage gain should also be 20 dB. For a positive initial quantity and half-life, the calculation at one half-life should return exactly half of the initial quantity within normal floating-point rounding.

## AI Assistance Disclosure

VS Code Copilot / AI assisted with boilerplate structure, Java syntax, formatting, Javadoc-style comments, console-menu structure, input-loop code, and debugging suggestions. The engineering formulas and validation behavior were reviewed manually. The formulas were manually verified against known test cases, including \(10\log_{10}(100/1)=20\) dB and the half-life relation \(N(t)=N_0/2\) at \(t=t_{1/2}\). AI-generated code was not treated as authoritative without source review and independent test checks.
