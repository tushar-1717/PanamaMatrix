
package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

public class OffHeapMemory {

    public static void main(String[] args) {

        try (Arena arena = Arena.ofConfined()) {

            // Allocate memory for 3 double values
            MemorySegment memory = arena.allocate(24);

            // Store financial data
            memory.set(ValueLayout.JAVA_DOUBLE, 0, 1000.0);
            memory.set(ValueLayout.JAVA_DOUBLE, 8, 1050.0);
            memory.set(ValueLayout.JAVA_DOUBLE, 16, 0.20);

            
            
            // Read financial data
            double stockPrice =
                    memory.get(ValueLayout.JAVA_DOUBLE, 0);

            double strikePrice =
                    memory.get(ValueLayout.JAVA_DOUBLE, 8);

            double volatility =
                    memory.get(ValueLayout.JAVA_DOUBLE, 16);

            // Display results
            System.out.println("PANAMAMATRIX FINANCIAL DATA");
            System.out.println("---------------------------");

            System.out.println("Stock Price: " + stockPrice);
            System.out.println("Strike Price: " + strikePrice);
            System.out.println("Volatility: " + volatility);

            System.out.println("---------------------------");
            System.out.println("Memory Used: "
                    + memory.byteSize() + " bytes");
        }
    }
}