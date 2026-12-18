package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

public class OffHeapMemoryBenchmark {

    public static void main(String[] args) {

    
        long sizeInMB = 256;
        long sizeInBytes = sizeInMB * 1024 * 1024;

        System.out.println("PANAMAMATRIX OFF-HEAP MEMORY TEST");
        System.out.println("--------------------------------");
        System.out.println("Requested Memory: " + sizeInMB + " MB");
    
        try (Arena arena = Arena.ofConfined()) {

            MemorySegment memory = arena.allocate(sizeInBytes);

            System.out.println("Allocated Memory: "
                    + memory.byteSize() + " bytes");

            System.out.println("Allocation Status: SUCCESS");

        } catch (OutOfMemoryError e) {

            System.out.println("Allocation Status: FAILED");
            System.out.println(e.getMessage());
        }

        System.out.println("Memory Arena: Closed");
    }
}


