package com.panamamatrix.backend;

public class PricingResponse {

    private double callPrice;
    private double delta;
    private double gamma;
    private double theta;
    private double vega;

    public PricingResponse(
            double callPrice,
            double delta,
            double gamma,
            double theta,
            double vega) {

                
        this.callPrice = callPrice;
        this.delta = delta;
        this.gamma = gamma;
        this.theta = theta;
        this.vega = vega;
    }

    public double getCallPrice() {
        return callPrice;
    }

    public double getDelta() {
        return delta;
    }

    public double getGamma() {
        return gamma;
    }

    public double getTheta() {
        return theta;
    }

    public double getVega() {
        return vega;
    }
}

