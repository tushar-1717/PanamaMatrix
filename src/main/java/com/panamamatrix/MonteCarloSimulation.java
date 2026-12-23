package com.panamamatrix;

import java.util.Random;

public class MonteCarloSimulation {

    public static double calculateCallPrice(
            double stock,
            double strike,
            double time,
            double rate,
            double volatility,
            int simulations) {

                
        Random random = new Random(12345L);

        double totalPayoff = 0.0;

        for (int i = 0; i < simulations; i++) {

            
            double z = random.nextGaussian();

            double futureStock = stock * Math.exp(
                    (rate - 0.5 * volatility * volatility) * time
                    + volatility * Math.sqrt(time) * z
            );


            
            double payoff = Math.max(futureStock - strike, 0.0);

            totalPayoff += payoff;
        }

        double averagePayoff = totalPayoff / simulations;

        return Math.exp(-rate * time) * averagePayoff;
    }
}