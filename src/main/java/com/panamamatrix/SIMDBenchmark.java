package com.panamamatrix;

import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.VectorSpecies;

public class SIMDBenchmark {

    static final VectorSpecies<Float> SPECIES =
            FloatVector.SPECIES_256;

    static final int SIZE = 5_000_000;
    static final int WARMUP_RUNS = 5;
    static final int MEASURED_RUNS = 10;

    public static void main(String[] args) {

        float[] arrayA = new float[SIZE];
        float[] arrayB = new float[SIZE];

        float[] scalarResult = new float[SIZE];
        float[] simdResult = new float[SIZE];

        // Generate data
        for (int i = 0; i < SIZE; i++) {
            arrayA[i] = i * 1.5f;
            arrayB[i] = i * 2.5f;
        }

        // Warm-up
        for (int i = 0; i < WARMUP_RUNS; i++) {
            scalarAddition(arrayA, arrayB, scalarResult);
            simdAddition(arrayA, arrayB, simdResult);
        }

        double scalarTotal = 0;
        double simdTotal = 0;

        // Alternating benchmark runs
        for (int i = 1; i <= MEASURED_RUNS; i++) {

            long start;
            long end;

            if (i % 2 == 1) {

                start = System.nanoTime();
                scalarAddition(arrayA, arrayB, scalarResult);
                end = System.nanoTime();

                scalarTotal += end - start;

                start = System.nanoTime();
                simdAddition(arrayA, arrayB, simdResult);
                end = System.nanoTime();

                simdTotal += end - start;

            } else {

                start = System.nanoTime();
                simdAddition(arrayA, arrayB, simdResult);
                end = System.nanoTime();

                simdTotal += end - start;

                start = System.nanoTime();
                scalarAddition(arrayA, arrayB, scalarResult);
                end = System.nanoTime();

                scalarTotal += end - start;
            }
        }

        double scalarAverage =
                scalarTotal / MEASURED_RUNS / 1_000_000.0;

        double simdAverage =
                simdTotal / MEASURED_RUNS / 1_000_000.0;

        boolean correct = true;

        for (int i = 0; i < SIZE; i++) {
            if (scalarResult[i] != simdResult[i]) {
                correct = false;
                break;
            }
        }

        System.out.println("PANAMAMATRIX SIMD BENCHMARK");
        System.out.println("--------------------------------");

        System.out.println("Array Size: " + SIZE);
        System.out.println("Warm-up Runs: " + WARMUP_RUNS);
        System.out.println("Measured Runs: " + MEASURED_RUNS);

        System.out.printf(
                "Scalar Average: %.3f ms%n", scalarAverage);

        System.out.printf(
                "SIMD Average: %.3f ms%n", simdAverage);

        System.out.printf(
                "Speedup: %.2fx%n",
                scalarAverage / simdAverage);

        System.out.println("Results Match: " + correct);
    }

    // Scalar addition
    public static void scalarAddition(
            float[] a, float[] b, float[] result) {

        for (int i = 0; i < a.length; i++) {
            result[i] = a[i] + b[i];
        }
    }

    // SIMD addition
    public static void simdAddition(
            float[] a, float[] b, float[] result) {

        int i = 0;

        for (; i < SPECIES.loopBound(a.length);
                i += SPECIES.length()) {

            FloatVector va =
                    FloatVector.fromArray(SPECIES, a, i);

            FloatVector vb =
                    FloatVector.fromArray(SPECIES, b, i);

            FloatVector sum = va.add(vb);

            sum.intoArray(result, i);
        }

        // Remaining values
        for (; i < a.length; i++) {
            result[i] = a[i] + b[i];
        }
    }
}















