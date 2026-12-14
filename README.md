# PanamaMatrix
## Off-Heap Quantitative Pricing Engine

PanamaMatrix is a high-performance quantitative finance application developed using modern Java technologies. It focuses on financial option pricing, off-heap memory management, SIMD computation, native C interoperability and high-throughput market data processing.

The project demonstrates how modern Java capabilities can be applied to computationally intensive financial applications.

---

## 1. Project Objectives

- Implement Black-Scholes option pricing.
- Develop Monte Carlo option price simulation.
- Manage off-heap memory using Project Panama.
- Improve numerical computation using the Java Vector API.
- Integrate native C functions using the Foreign Function and Memory API.
- Process market data using LMAX Disruptor.
- Explore low-latency garbage collection using ZGC.
- Evaluate performance through benchmarking.

## 2. Technologies Used

| Technology | Purpose |
|---|---|
| Java 25 | Core programming language |
| Project Panama | Foreign memory and native interoperability |
| Java Vector API | SIMD computation |
| C | Native mathematical functions |
| LMAX Disruptor | Market data event processing |
| ZGC | Low-latency garbage collection |
| Maven | Build and dependency management |
| Spring Boot | REST API extension |
| React | Frontend dashboard |

## 3. System Modules

### 3.1 Black-Scholes Pricing Engine
Calculates European call option prices using the Black-Scholes mathematical model.

### 3.2 Monte Carlo Simulation
Estimates option prices through repeated random simulations of future stock prices.

### 3.3 Off-Heap Memory Manager
Uses Java Foreign Memory API components:
- Arena
- MemorySegment
- ValueLayout

Demonstrates allocation, reading, writing and controlled memory release.

### 3.4 SIMD Mathematical Engine
Uses Java Vector API with 256-bit DoubleVector operations to calculate multiple option prices efficiently.

### 3.5 Native C Interoperability
Uses Java Foreign Function and Memory API to invoke native C functions without JNI wrappers.

### 3.6 Market Data Processing
Uses LMAX Disruptor and RingBuffer architecture to process market data events.

### 3.7 Garbage Collection
Tests Java's Z Garbage Collector for low-latency memory management.

### 3.8 Greeks Calculation
Calculates:
- Delta
- Gamma
- Theta
- Vega

## 4. Performance Results

### SIMD Black-Scholes Benchmark

| Measurement | Result |
|---|---:|
| Scalar Average | 62.113 ms |
| SIMD Average | 9.191 ms |
| Speedup | 6.76x |
| Results Match | Yes |

### Monte Carlo Benchmark

| Implementation | Average Time |
|---|---:|
| Heap-Based | 8.990 ms |
| Original Off-Heap | 10.494 ms |
| Optimized Off-Heap | 9.526 ms |

### Disruptor Wait Strategy Benchmark

| Strategy | Throughput |
|---|---:|
| Blocking | 7,136,509 events/sec |
| Busy Spin | 14,400,681 events/sec |
| Yielding | 13,000,939 events/sec |

### Native C Validation

Java and native C Black-Scholes calculations were compared.

- Java price: 7.4897231240
- Native C price: 7.4897306692
- Absolute difference: 0.0000075452
- Validation: PASSED

*Benchmark results are specific to the tested hardware and software environment.*

## 5. Command-Line Interface

The project provides an integrated CLI with the following options:

1. Black-Scholes Pricing
2. Monte Carlo Simulation
3. Off-Heap Memory Demo
4. Greeks Calculation
5. SIMD Black-Scholes Pricing
6. Native C Black-Scholes
7. Exit

All seven CLI options were successfully tested.

## 6. System Requirements

- Windows 11
- Java JDK 25
- Maven 3.10.2
- MSYS2 UCRT64 GCC for native C compilation
- Node.js and npm for the optional React frontend
- Available RAM appropriate for the selected memory allocation tests

## 7. Installation and Execution

### Clone the repository

```bash
git clone https://github.com/tushar-1717/PanamaMatrix.git
cd PanamaMatrix
```

### Configure Java 25 in PowerShell

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.5.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

### Compile the project

```powershell
mvn clean compile
```

### Compile the native C library

```powershell
gcc -shared -o src\main\c\libnative_math.dll src\main\c\native_math.c -lm
```

### Run the CLI

```powershell
java --add-modules jdk.incubator.vector --enable-native-access=ALL-UNNAMED -cp target\classes com.panamamatrix.PanamaMatrixCLI
```

Run this command from the project root directory.

## 8. Optional Full-Stack Extension

The project also includes a web-based extension:

- React frontend for financial inputs and pricing results.
- Spring Boot backend providing REST API endpoints.
- Integration with the pricing engine.

The web extension is an additional interface to the core quantitative pricing engine.

## 9. Hardware Limitation

The original project specification includes a 2 GB off-heap allocation target.

During testing, 64 MB and 256 MB allocations were successful. The 512 MB and 2 GB tests were deferred because of limited available physical memory on the development computer.

The 2 GB allocation requirement is therefore not claimed as completed.

## 10. Future Enhancements

- Validate larger off-heap allocations on higher-memory hardware.
- Improve memory and latency profiling.
- Expand Monte Carlo and SIMD benchmarks.
- Add additional financial pricing models.
- Improve the web dashboard and market data integration.

## 11. Author

**Project:** PanamaMatrix – Off-Heap Quantitative Pricing Engine

**GitHub Repository:**  
https://github.com/tushar-1717/PanamaMatrix
