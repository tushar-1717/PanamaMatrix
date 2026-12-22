package com.panamamatrix;

import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.VectorSpecies;

public class SIMDAddition {

    static final VectorSpecies<Float> SPECIES =
            FloatVector.SPECIES_256;

    public static void main(String[] args) {

        float[] arrayA = {10, 20, 30, 40, 50, 60, 70, 80};
        float[] arrayB = {2, 4, 6, 8, 10, 12, 14, 16};

        float[] result = new float[arrayA.length];

        int i = 0;

        // SIMD vector processing
        for (; i < SPECIES.loopBound(arrayA.length);
                i += SPECIES.length()) {

            FloatVector a =
                    FloatVector.fromArray(SPECIES, arrayA, i);

            FloatVector b =
                    FloatVector.fromArray(SPECIES, arrayB, i);

            FloatVector sum = a.add(b);

            sum.intoArray(result, i);
        }



        
        // Process remaining values
        for (; i < arrayA.length; i++) {
            result[i] = arrayA[i] + arrayB[i];
        }

        System.out.println("PANAMAMATRIX SIMD ENGINE");
        System.out.println("------------------------");

        for (int j = 0; j < result.length; j++) {
            System.out.println(
                    arrayA[j] + " + " + arrayB[j]
                    + " = " + result[j]
            );
        }
    }
}













