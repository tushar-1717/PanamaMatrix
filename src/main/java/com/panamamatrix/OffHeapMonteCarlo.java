package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Random;

public class OffHeapMonteCarlo {

    public static double calculateCallPrice(
            double stock,
            double strike,
            double time,
            double rate,
            double volatility,
            int simulations) {
                
        Random random = new Random(12345L);
        

        
        try (Arena arena = Arena.ofConfined()) {

            MemorySegment memory =
                    arena.allocate((long) simulations * Double.BYTES);

            double totalPayoff = 0.0;

            // Generate and store future stock prices
            for (int i = 0; i < simulations; i++) {

                double z = random.nextGaussian();

                double futureStock = stock * Math.exp(
                        (rate - 0.5 * volatility * volatility) * time
                        + volatility * Math.sqrt(time) * z
                );

                memory.set(
                        ValueLayout.JAVA_DOUBLE,
                        (long) i * Double.BYTES,
                        futureStock
                );
            }

            // Read prices and calculate payoffs
            for (int i = 0; i < simulations; i++) {

                double futureStock = memory.get(
                        ValueLayout.JAVA_DOUBLE,
                        (long) i * Double.BYTES
                );

                double payoff =
                        Math.max(futureStock - strike, 0.0);

                totalPayoff += payoff;
            }

            double averagePayoff = totalPayoff / simulations;

            return Math.exp(-rate * time) * averagePayoff;
        }
    }
}

