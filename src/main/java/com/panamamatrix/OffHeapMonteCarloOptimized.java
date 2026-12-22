
package com.panamamatrix;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.util.Random;

public class OffHeapMonteCarloOptimized {

        public static double calculateCallPrice(
                        double stock,
                        double strike,
                        double time,
                        double rate,
                        double volatility,
                        int simulations) {

                Random random = new Random(12345L);

                try (Arena arena = Arena.ofConfined()) {

                        // Allocate off-heap memory for one payoff total
                        MemorySegment memory = arena.allocate(Double.BYTES);

                        // Initialize total payoff
                        memory.set(ValueLayout.JAVA_DOUBLE, 0, 0.0);

                        // Run Monte Carlo simulations
                        for (int i = 0; i < simulations; i++) {

                                double z = random.nextGaussian();

                                double futureStock = stock * Math.exp(
                                                (rate - 0.5 * volatility * volatility) * time
                                                                + volatility * Math.sqrt(time) * z);

                                // Calculate payoff immediately
                                double payoff = Math.max(futureStock - strike, 0.0);

                                // Read current total
                                double totalPayoff = memory.get(ValueLayout.JAVA_DOUBLE, 0);

                                // Update total in off-heap memory
                                memory.set(
                                                ValueLayout.JAVA_DOUBLE,
                                                0,
                                                totalPayoff + payoff);
                        }

                        // Read final total payoff
                        double totalPayoff = memory.get(ValueLayout.JAVA_DOUBLE, 0);

                        double averagePayoff = totalPayoff / simulations;

                        return Math.exp(-rate * time) * averagePayoff;
                }
        }
}














































