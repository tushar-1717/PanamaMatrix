package com.panamamatrix;

public class BlackScholes {

    // Calculate the cumulative normal distribution
    public static double normalCDF(double x) {
        double t = 1.0 / (1.0 + 0.2316419 * Math.abs(x));

        double d = 0.3989423 * Math.exp(-x * x / 2.0);

        double probability = d * t *
                (0.3193815 + t * (-0.3565638 +
                        t * (1.781478 + t * (-1.821256 +
                                t * 1.330274))));

                                
        if (x >= 0) {
            return 1.0 - probability;
        } else {
            return probability;
        }
    }

    // Calculate Black-Scholes Call Price
    public static double callPrice(
            double S, double K, double T,
            double r, double sigma) {

        double d1 = (Math.log(S / K)
                + (r + sigma * sigma / 2.0) * T)
                / (sigma * Math.sqrt(T));

        double d2 = d1 - sigma * Math.sqrt(T);

        return S * normalCDF(d1)
                - K * Math.exp(-r * T) * normalCDF(d2);
    }



    public static void main(String[] args) {

        double stockPrice = 1000.0;
        double strikePrice = 1050.0;
        double time = 30.0 / 365.0;
        double riskFreeRate = 0.06;
        double volatility = 0.20;

        double price = callPrice(
                stockPrice,
                strikePrice,
                time,
                riskFreeRate,
                volatility);

        System.out.println("PANAMAMATRIX PRICING ENGINE");
        System.out.println("--------------------------");
        System.out.printf("Call Option Price: %.2f%n", price);
    }

    public static double callDelta(
            double S,
            double K,
            double T,
            double r,
            double sigma) {

        double d1 = (Math.log(S / K)
                + (r + 0.5 * sigma * sigma) * T) / (sigma * Math.sqrt(T));

        return normalCDF(d1);
    }

    public static double callGamma(
            double S,
            double K,
            double T,
            double r,
            double sigma) {

        double d1 = (Math.log(S / K)
                + (r + 0.5 * sigma * sigma) * T) / (sigma * Math.sqrt(T));

        double density = Math.exp(-0.5 * d1 * d1)
                / Math.sqrt(2.0 * Math.PI);

        return density / (S * sigma * Math.sqrt(T));
    }

    public static double callTheta(
            double S,
            double K,
            double T,
            double r,
            double sigma) {

        double d1 = (Math.log(S / K)
                + (r + 0.5 * sigma * sigma) * T) / (sigma * Math.sqrt(T));

        double d2 = d1 - sigma * Math.sqrt(T);

        double density = Math.exp(-0.5 * d1 * d1)
                / Math.sqrt(2.0 * Math.PI);

        double theta = -(S * density * sigma)
                / (2.0 * Math.sqrt(T))
                - r * K * Math.exp(-r * T) * normalCDF(d2);

        return theta / 365.0;
    }

    public static double callVega(
            double S,
            double K,
            double T,
            double r,
            double sigma) {

        double d1 = (Math.log(S / K)
                + (r + 0.5 * sigma * sigma) * T) / (sigma * Math.sqrt(T));

        double density = Math.exp(-0.5 * d1 * d1)
                / Math.sqrt(2.0 * Math.PI);

        return S * density * Math.sqrt(T) / 100.0;
    }
}