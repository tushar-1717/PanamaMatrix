package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

public class PanamaMatrixEngine {

  public static void main(String[] args) {

    // Create off-heap memory
    try (Arena arena = Arena.ofConfined()) {

      // Allocate memory for 5 financial inputs
      MemorySegment memory = arena.allocate(40);

      // Store financial inputs in off-heap memory
      memory.set(ValueLayout.JAVA_DOUBLE, 0, 1000.0);
      memory.set(ValueLayout.JAVA_DOUBLE, 8, 1050.0);
      memory.set(ValueLayout.JAVA_DOUBLE, 16, 30.0 / 365.0);
      memory.set(ValueLayout.JAVA_DOUBLE, 24, 0.06);
      memory.set(ValueLayout.JAVA_DOUBLE, 32, 0.20);

      // Read financial inputs from off-heap memory
      double stockPrice = memory.get(ValueLayout.JAVA_DOUBLE, 0);

      double strikePrice = memory.get(ValueLayout.JAVA_DOUBLE, 8);

      double time = memory.get(ValueLayout.JAVA_DOUBLE, 16);

      double riskFreeRate = memory.get(ValueLayout.JAVA_DOUBLE, 24);

      double volatility = memory.get(ValueLayout.JAVA_DOUBLE, 32);

      // Calculate option price
      double optionPrice = BlackScholes.callPrice(
          stockPrice,
          strikePrice,
          time,
          riskFreeRate,
          volatility);

      double delta = BlackScholes.callDelta(
          stockPrice,
          strikePrice,
          time,
          riskFreeRate,
          volatility);

      double gamma = BlackScholes.callGamma(
          stockPrice,
          strikePrice,
          time,
          riskFreeRate,
          volatility);
          
      double theta = BlackScholes.callTheta(
          stockPrice,
          strikePrice,
          time,
          riskFreeRate,
          volatility);

      double vega = BlackScholes.callVega(
          stockPrice,
          strikePrice,
          time,
          riskFreeRate,
          volatility);

      // Display results
      System.out.println("================================");
      System.out.println("     PANAMAMATRIX ENGINE");
      System.out.println("================================");

      System.out.println("Stock Price: " + stockPrice);
      System.out.println("Strike Price: " + strikePrice);
      System.out.println("Time to Expiry: " + time);
      System.out.println("Risk-Free Rate: " + riskFreeRate);
      System.out.println("Volatility: " + volatility);

      System.out.println("--------------------------------");
      System.out.printf("Call Option Price: %.2f%n", optionPrice);
      System.out.printf("Call Option Delta: %.4f%n", delta);
      System.out.printf("Call Option Gamma: %.6f%n", gamma);
      System.out.printf("Call Option Theta: %.6f%n", theta);
      System.out.printf("Call Option Vega: %.6f%n", vega);


      System.out.println("Memory Used: "
          + memory.byteSize() + " bytes");


          
      System.out.println("================================");
    }
  }
}

















