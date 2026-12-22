
package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.file.Path;

public class NativeCInterop {

    public static void main(String[] args) throws Throwable {

        Linker linker = Linker.nativeLinker();

        try (Arena arena = Arena.ofConfined()) {

            // Load native C library
            SymbolLookup library = SymbolLookup.libraryLookup(
                    Path.of("src/main/c/libnative_math.dll"),
                    arena
            );

            // Find native C Black-Scholes function
            MemorySegment function = library.find("nativeCallPrice")
                    .orElseThrow();

            FunctionDescriptor descriptor = FunctionDescriptor.of(
                    ValueLayout.JAVA_DOUBLE,
                    ValueLayout.JAVA_DOUBLE,
                    ValueLayout.JAVA_DOUBLE,
                    ValueLayout.JAVA_DOUBLE,
                    ValueLayout.JAVA_DOUBLE,
                    ValueLayout.JAVA_DOUBLE
            );

            MethodHandle nativeCallPrice = linker.downcallHandle(
                    function,
                    descriptor
            );

            // Black-Scholes inputs
            double S = 1000.0;
            double K = 1050.0;
            double T = 30.0 / 365.0;
            double r = 0.06;
            double sigma = 0.20;

            // Calculate using Java
            double javaPrice = BlackScholes.callPrice(
                    S, K, T, r, sigma
            );

            // Calculate using native C
            double cPrice = (double) nativeCallPrice.invokeExact(
                    S, K, T, r, sigma
            );

            // Compare results
            double difference = Math.abs(javaPrice - cPrice);

            double percentageError =
                    (difference / Math.abs(cPrice)) * 100.0;

            System.out.println("PANAMAMATRIX JAVA VS NATIVE C");
            System.out.println("--------------------------------");

            System.out.printf("Java Call Price: %.10f%n", javaPrice);
            System.out.printf("Native C Price:  %.10f%n", cPrice);

            System.out.println("--------------------------------");

            System.out.printf("Absolute Difference: %.10f%n",
                    difference);

            System.out.printf("Percentage Error: %.8f%%%n",
                    percentageError);

            System.out.println("--------------------------------");

            if (difference < 0.00001) {
                System.out.println("VALIDATION: PASSED");
            } else {
                System.out.println("VALIDATION: NEEDS REVIEW");
            }
        }
    }
}




