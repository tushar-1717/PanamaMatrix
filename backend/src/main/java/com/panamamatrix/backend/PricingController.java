package com.panamamatrix.backend;

import com.panamamatrix.backend.engine.BlackScholes;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    @GetMapping("/call")
    public PricingResponse calculateCallPrice(
            @RequestParam double stock,
            @RequestParam double strike,
            @RequestParam double time,
            @RequestParam double rate,
            @RequestParam double volatility) {

        double price = BlackScholes.callPrice(
                stock, strike, time, rate, volatility);

        double delta = BlackScholes.callDelta(
                stock, strike, time, rate, volatility);

        double gamma = BlackScholes.callGamma(
                stock, strike, time, rate, volatility);

        double theta = BlackScholes.callTheta(
                stock, strike, time, rate, volatility);

        
        double vega = BlackScholes.callVega(
                stock, strike, time, rate, volatility);

        return new PricingResponse(
                price, delta, gamma, theta, vega);
    }
}

