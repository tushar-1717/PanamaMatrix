
package com.panamamatrix;

import java.util.Scanner;

public class PanamaMatrixCLI {

  public static void main(String[] args) {

    Scanner scanner = new Scanner(System.in);

    int choice;

    do {

      System.out.println("\n====================================");
      System.out.println("       PANAMAMATRIX ENGINE");
      System.out.println("====================================");
      System.out.println("1. Black-Scholes Pricing");
      System.out.println("2. Monte Carlo Simulation");
      System.out.println("3. Off-Heap Memory Demo");
      System.out.println("4. Greeks Calculation");
      System.out.println("5. SIMD Black-Scholes Pricing");
      System.out.println("6. Native C Black-Scholes");
      System.out.println("7. Exit");
      System.out.println("====================================");

      System.out.print("Enter your choice: ");

      choice = scanner.nextInt();

      switch (choice) {

        case 1:

          BlackScholes.main(new String[0]);
          break;

        case 2:

          System.out.println("\nPANAMAMATRIX MONTE CARLO SIMULATION");
          System.out.println("----------------------------------");

          
          
          double monteCarloPrice = MonteCarloSimulation.calculateCallPrice(
              1000.0,
              1050.0,
              30.0 / 365.0,
              0.06,
              0.20,
              100000);

          System.out.printf(
              "Monte Carlo Call Price: %.6f%n",
              monteCarloPrice);

          break;

        case 3:

          OffHeapMemory.main(new String[0]);
          break;

        case 4:

          System.out.println("\nPANAMAMATRIX GREEKS");
          System.out.println("----------------------------");

          double stock = 1000.0;
          double strike = 1050.0;
          double time = 30.0 / 365.0;
          double rate = 0.06;
          double volatility = 0.20;

          System.out.printf(
              "Delta: %.6f%n",
              BlackScholes.callDelta(
                  stock, strike, time, rate, volatility));

          System.out.printf(
              "Gamma: %.6f%n",
              BlackScholes.callGamma(
                  stock, strike, time, rate, volatility));

          System.out.printf(
              "Theta: %.6f%n",
              BlackScholes.callTheta(
                  stock, strike, time, rate, volatility));

          System.out.printf(
              "Vega: %.6f%n",
              BlackScholes.callVega(
                  stock, strike, time, rate, volatility));

          break;

        case 5:

          SIMDBlackScholes.main(new String[0]);
          break;

        case 6:

          try {
            NativeCInterop.main(new String[0]);
          } catch (Throwable e) {
            System.out.println("Native C execution failed!");
            e.printStackTrace();
          }

          break;

        case 7:

          System.out.println(
              "Thank you for using PanamaMatrix!");

          break;

        default:

          System.out.println(
              "Invalid choice. Please try again.");
      }

    } while (choice != 7);

    scanner.close();
  }
}


















