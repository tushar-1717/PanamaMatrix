
package com.panamamatrix;

import java.util.Random;

public class SIMDBlackScholesBenchmark {

        private static final int SIZE = 500_000;
        private static final int WARMUP_RUNS = 5;
        private static final int MEASURED_RUNS = 10;

        public static void main(String[] args) {

                double[] stock = new double[SIZE];
                double[] strike = new double[SIZE];

                double[] scalarResults = new double[SIZE];
                double[] simdResults = new double[SIZE];

                double time = 30.0 / 365.0;
                double rate = 0.06;
                double volatility = 0.20;

                // Generate repeatable test data
                Random random = new Random(12345);

                for (int i = 0; i < SIZE; i++) {
                        stock[i] = 900.0 + random.nextDouble() * 200.0;
                        strike[i] = 1050.0;
                }

                System.out.println("PANAMAMATRIX SIMD BLACK-SCHOLES BENCHMARK");
                System.out.println("------------------------------------------");
                System.out.println("Options: " + SIZE);
                System.out.println("Warm-up Runs: " + WARMUP_RUNS);
                System.out.println("Measured Runs: " + MEASURED_RUNS);

                // Warm-up both implementations
                for (int i = 0; i < WARMUP_RUNS; i++) {

                        calculateScalar(
                                        stock, strike, scalarResults,
                                        time, rate, volatility);

                        SIMDBlackScholes.simdCallPrice(
                                        stock, strike, simdResults,
                                        time, rate, volatility);
                }

                long scalarTotal = 0;
                long simdTotal = 0;

                // Measure both implementations
                for (int run = 0; run < MEASURED_RUNS; run++) {

                        long start = System.nanoTime();

                        calculateScalar(
                                        stock, strike, scalarResults,
                                        time, rate, volatility);

                        long scalarTime = System.nanoTime() - start;

                        start = System.nanoTime();

                        SIMDBlackScholes.simdCallPrice(
                                        stock, strike, simdResults,
                                        time, rate, volatility);

                        long simdTime = System.nanoTime() - start;

                        scalarTotal += scalarTime;
                        simdTotal += simdTime;
                }

                double scalarAverage = scalarTotal / (double) MEASURED_RUNS / 1_000_000.0;

                double simdAverage = simdTotal / (double) MEASURED_RUNS / 1_000_000.0;

                double speedup = scalarAverage / simdAverage;

                // Verify every result
                boolean resultsMatch = true;
                double maxDifference = 0.0;

                for (int i = 0; i < SIZE; i++) {

                        double difference = Math.abs(
                                        scalarResults[i] - simdResults[i]);

                        maxDifference = Math.max(maxDifference, difference);

                        if (difference > 1e-10) {
                                resultsMatch = false;
                                break;
                        }
                }

                System.out.println("\nBENCHMARK RESULTS");
                System.out.println("------------------------------------------");

                System.out.printf(
                                "Scalar Average: %.3f ms%n", scalarAverage);

                System.out.printf(
                                "SIMD Average: %.3f ms%n", simdAverage);

                System.out.printf(
                                "Speedup: %.2fx%n", speedup);

                System.out.println(
                                "Results Match: " + resultsMatch);

                System.out.printf(
                                "Maximum Difference: %.12f%n", maxDifference);
        }

        // Calculate all option prices using scalar processing
        private static void calculateScalar(
                        double[] stock,
                        double[] strike,
                        double[] result,
                        double time,
                        double rate,
                        double volatility) {

                for (int i = 0; i < stock.length; i++) {

                        result[i] = SIMDBlackScholes.scalarCallPrice(
                                        stock[i],
                                        strike[i],
                                        time,
                                        rate,
                                        volatility);
                }
        }
}




