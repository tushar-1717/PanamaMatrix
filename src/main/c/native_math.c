#include <stdio.h>
#include <math.h>
// Native C addition function
double nativeAdd(double a, double b) {
    return a + b;
}


// Native C function that processes off-heap data
double nativeSum(const double* values, int length) {

    double sum = 0.0;

    for (int i = 0; i < length; i++) {
        sum += values[i];
    }

    return sum;
}


double nativeNormalCDF(double x) {
    return 0.5 * erfc(-x / sqrt(2.0));
}

double nativeCallPrice(
    double S,
    double K,
    double T,
    double r,
    double sigma
) {
    double d1 = (
        log(S / K) +
        (r + 0.5 * sigma * sigma) * T
    ) / (sigma * sqrt(T));

    double d2 = d1 - sigma * sqrt(T);

    double callPrice =
        S * nativeNormalCDF(d1)
        - K * exp(-r * T) * nativeNormalCDF(d2);

    return callPrice;
}
