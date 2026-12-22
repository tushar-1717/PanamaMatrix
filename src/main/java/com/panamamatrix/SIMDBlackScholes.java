
package com.panamamatrix;

import jdk.incubator.vector.DoubleVector;
import jdk.incubator.vector.VectorSpecies;
import jdk.incubator.vector.VectorOperators;

public class SIMDBlackScholes {

  static final VectorSpecies<Double> SPECIES = DoubleVector.SPECIES_256;

  // Scalar Cumulative Normal Distribution
  public static double normalCDF(double x) {

    double t = 1.0 / (1.0 + 0.2316419 * Math.abs(x));

    double d = 0.3989422804014327
        * Math.exp(-x * x / 2.0);

    double probability = 1.0 - d * t * (0.319381530
        + t * (-0.356563782
            + t * (1.781477937
                + t * (-1.821255978
                    + t * 1.330274429))));

    return x >= 0 ? probability : 1.0 - probability;
  }

  // SIMD Cumulative Normal Distribution
  public static DoubleVector normalCDFVector(DoubleVector x) {

    DoubleVector one = DoubleVector.broadcast(SPECIES, 1.0);

    DoubleVector t = one.div(
        one.add(x.abs().mul(0.2316419)));

    DoubleVector exponent = x.mul(x).mul(-0.5);

    DoubleVector d = exponent.lanewise(
        VectorOperators.EXP).mul(0.3989422804014327);

    DoubleVector polynomial = t.mul(1.330274429)
        .sub(1.821255978);

    polynomial = polynomial.mul(t).add(1.781477937);
    polynomial = polynomial.mul(t).sub(0.356563782);
    polynomial = polynomial.mul(t).add(0.319381530);

    DoubleVector probability = one.sub(
        d.mul(t).mul(polynomial));

    var negativeMask = x.compare(
        VectorOperators.LT, 0.0);

    return probability.blend(
        one.sub(probability),
        negativeMask);
  }

  // Scalar Black-Scholes calculation
  public static double scalarCallPrice(
      double stock,
      double strike,
      double time,
      double rate,
      double volatility) {

    double sqrtTime = Math.sqrt(time);

    double d1 = (Math.log(stock / strike)
        + (rate + volatility * volatility / 2.0) * time) / (volatility * sqrtTime);

    double d2 = d1 - volatility * sqrtTime;

    return stock * normalCDF(d1)
        - strike * Math.exp(-rate * time) * normalCDF(d2);
  }

  // SIMD Black-Scholes calculation
  public static void simdCallPrice(
      double[] stock,
      double[] strike,
      double[] result,
      double time,
      double rate,
      double volatility) {

    if (stock.length != strike.length
        || stock.length != result.length) {
      throw new IllegalArgumentException(
          "Array sizes must match.");
    }

    if (time <= 0 || volatility <= 0) {
      throw new IllegalArgumentException(
          "Time and volatility must be positive.");
    }

    int i = 0;

    double sqrtTime = Math.sqrt(time);
    double discount = Math.exp(-rate * time);

    double factor = (rate + volatility * volatility / 2.0)
        * time;

    double denominator = volatility * sqrtTime;

    // Process four options together
    for (; i < SPECIES.loopBound(stock.length); i += SPECIES.length()) {

      DoubleVector s = DoubleVector.fromArray(SPECIES, stock, i);

      DoubleVector k = DoubleVector.fromArray(SPECIES, strike, i);

      DoubleVector d1 = s.div(k)
          .lanewise(VectorOperators.LOG)
          .add(factor)
          .div(denominator);

      DoubleVector d2 = d1.sub(denominator);

      DoubleVector cdf1 = normalCDFVector(d1);

      DoubleVector cdf2 = normalCDFVector(d2);

      DoubleVector price = s.mul(cdf1)
          .sub(k.mul(discount).mul(cdf2));

      price.intoArray(result, i);
    }

    // Process remaining elements
    for (; i < stock.length; i++) {

      result[i] = scalarCallPrice(
          stock[i],
          strike[i],
          time,
          rate,
          volatility);
    }
  }

  public static void main(String[] args) {

    double time = 30.0 / 365.0;
    double rate = 0.06;
    double volatility = 0.20;

    double[] stock = {
        1000.0, 1010.0, 1020.0, 1030.0
    };

    double[] strike = {
        1050.0, 1050.0, 1050.0, 1050.0
    };

    double[] result = new double[stock.length];

    // Scalar calculation for first option
    double scalarPrice = scalarCallPrice(
        stock[0], strike[0],
        time, rate, volatility);

    // SIMD calculation for all four options
    simdCallPrice(
        stock, strike, result,
        time, rate, volatility);

    System.out.println("PANAMAMATRIX SIMD BLACK-SCHOLES");
    System.out.println("--------------------------------");

    System.out.printf(
        "Scalar Call Price: %.6f%n", scalarPrice);

    System.out.println("\nSIMD Call Prices:");

    for (int i = 0; i < result.length; i++) {
      System.out.printf(
          "Option %d: %.6f%n",
          i + 1, result[i]);
    }

    System.out.println("\nAccuracy Check:");

    for (int i = 0; i < result.length; i++) {

      double expected = scalarCallPrice(
          stock[i],
          strike[i],
          time,
          rate,
          volatility);

      double difference = Math.abs(expected - result[i]);
      
      System.out.printf(
          "Option %d Difference: %.12f%n",
          i + 1,
          difference);
    }
  }
}








