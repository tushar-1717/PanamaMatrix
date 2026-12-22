package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

public class OffHeapMemoryLifecycleTest {

    public static void main(String[] args) {

        System.out.println("PANAMAMATRIX MEMORY LIFECYCLE TEST");
        System.out.println("----------------------------------");

        MemorySegment memory;

        // Step 1: Allocate memory
        try (Arena arena = Arena.ofConfined()) {

            memory = arena.allocate(1024);

            System.out.println("Memory Allocated: "
                    + memory.byteSize() + " bytes");

            // Step 2: Write data
            memory.set(ValueLayout.JAVA_DOUBLE, 0, 1000.0);

            // Step 3: Read data
            double stockPrice =
                    memory.get(ValueLayout.JAVA_DOUBLE, 0);

            System.out.println("Stored Stock Price: " + stockPrice);

            System.out.println("Memory Status: ACTIVE");

        }

        // Step 4: Arena is now closed
        System.out.println("Arena Status: CLOSED");

        // Step 5: Verify memory is no longer accessible
        try {

            memory.get(ValueLayout.JAVA_DOUBLE, 0);

            System.out.println("ERROR: Memory is still accessible!");

        } catch (IllegalStateException e) {

            System.out.println(
                    "Memory Access After Close: BLOCKED"
            );

            System.out.println(
                    "Lifecycle Validation: PASSED"
            );
        }
    }
}



