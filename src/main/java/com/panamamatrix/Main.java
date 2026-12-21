
package com.panamamatrix;

public class Main {

    private static final int SIMULATIONS = 100000;
    private static final int WARMUP_RUNS = 3;
    private static final int MEASURED_RUNS = 5;

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("       PANAMAMATRIX ENGINE");
        System.out.println("======================================");

        System.out.println("\nMONTE CARLO PERFORMANCE BENCHMARK");
        System.out.println("--------------------------------------");

        benchmark("HEAP-BASED MONTE CARLO", 1);
        benchmark("ORIGINAL OFF-HEAP MONTE CARLO", 2);
        benchmark("OPTIMIZED OFF-HEAP MONTE CARLO", 3);

        System.out.println("\n======================================");
        System.out.println("       BENCHMARK COMPLETED");
        System.out.println("======================================");
    }

    
    
    private static void benchmark(String name, int type) {

        System.out.println("\n" + name);
        System.out.println("--------------------------------------");

        // Warm-up runs
        for (int i = 0; i < WARMUP_RUNS; i++) {
            calculate(type);
        }

        double totalTime = 0.0;
        double lastPrice = 0.0;

        // Measured runs
        for (int i = 1; i <= MEASURED_RUNS; i++) {

            long start = System.nanoTime();

            lastPrice = calculate(type);

            long end = System.nanoTime();

            double executionTime = (end - start) / 1_000_000.0;

            totalTime += executionTime;

            System.out.printf(
                    "Run %d: %.3f ms | Price: %.6f%n",
                    i, executionTime, lastPrice
            );
        }

        double averageTime = totalTime / MEASURED_RUNS;

        System.out.printf("Average Execution Time: %.3f ms%n",
                averageTime);

        System.out.printf("Final Call Price: %.6f%n", lastPrice);
    }

    private static double calculate(int type) {

        switch (type) {

            case 1:
                return MonteCarloSimulation.calculateCallPrice(
                        1000.0, 1050.0, 30.0 / 365.0,
                        0.06, 0.20, SIMULATIONS
                );

            case 2:
                return OffHeapMonteCarlo.calculateCallPrice(
                        1000.0, 1050.0, 30.0 / 365.0,
                        0.06, 0.20, SIMULATIONS
                );

            case 3:
                return OffHeapMonteCarloOptimized.calculateCallPrice(
                        1000.0, 1050.0, 30.0 / 365.0,
                        0.06, 0.20, SIMULATIONS
                );

            default:
                throw new IllegalArgumentException("Invalid benchmark type");
        }
    }
}