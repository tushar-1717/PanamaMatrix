package com.panamamatrix;

import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import com.lmax.disruptor.BlockingWaitStrategy;
import com.lmax.disruptor.BusySpinWaitStrategy;
import com.lmax.disruptor.YieldingWaitStrategy;
import com.lmax.disruptor.WaitStrategy;

import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;

public class DisruptorBenchmark {

        private static final int BUFFER_SIZE = 1024;
        private static final int TOTAL_EVENTS = 1000000;
        private static final int WARMUP_RUNS = 2;
        private static final int MEASURED_RUNS = 5;

        public static double runBenchmark(WaitStrategy strategy)
                        throws Exception {

                CountDownLatch latch = new CountDownLatch(TOTAL_EVENTS);

                Disruptor<MarketDataEvent> disruptor = new Disruptor<>(
                                new MarketDataEventFactory(),
                                BUFFER_SIZE,
                                Executors.defaultThreadFactory(),
                                ProducerType.SINGLE,
                                strategy);

                disruptor.handleEventsWith((event, sequence, endOfBatch) -> {
                        latch.countDown();
                });

                disruptor.start();

                RingBuffer<MarketDataEvent> ringBuffer = disruptor.getRingBuffer();

                long startTime = System.nanoTime();

                for (int i = 0; i < TOTAL_EVENTS; i++) {

                        long sequence = ringBuffer.next();

                        try {
                                MarketDataEvent event = ringBuffer.get(sequence);
                                event.set("AAPL", 1000.0 + (i % 100));
                        } finally {
                                ringBuffer.publish(sequence);
                        }
                }

                latch.await();

                long endTime = System.nanoTime();

                disruptor.shutdown();

                return (endTime - startTime) / 1_000_000.0;
        }

        public static void testStrategy(
                        String name, WaitStrategy strategy) throws Exception {

                System.out.println("\n" + name);
                System.out.println("--------------------------------");

                for (int i = 1; i <= WARMUP_RUNS; i++) {
                        runBenchmark(strategy);
                        System.out.println("Warm-up " + i + " completed");
                }

                double totalTime = 0;

                for (int i = 1; i <= MEASURED_RUNS; i++) {

                        double time = runBenchmark(strategy);
                        totalTime += time;

                        double throughput = TOTAL_EVENTS / (time / 1000.0);

                        System.out.printf(
                                        "Run %d: %.3f ms | %.0f events/sec%n",
                                        i, time, throughput);
                }

                
                
                double averageTime = totalTime / MEASURED_RUNS;

                double averageThroughput = TOTAL_EVENTS / (averageTime / 1000.0);

                System.out.printf("Average Time: %.3f ms%n", averageTime);
                System.out.printf(
                                "Average Throughput: %.0f events/sec%n",
                                averageThroughput);
        }

        public static void main(String[] args) throws Exception {

                System.out.println("PANAMAMATRIX WAIT STRATEGY COMPARISON");
                System.out.println("Events per test: " + TOTAL_EVENTS);

                testStrategy(
                                "BLOCKING WAIT STRATEGY",
                                new BlockingWaitStrategy());

                testStrategy(
                                "BUSY SPIN WAIT STRATEGY",
                                new BusySpinWaitStrategy());

                testStrategy(
                                "YIELDING WAIT STRATEGY",
                                new YieldingWaitStrategy());
        }
}
