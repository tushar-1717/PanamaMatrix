package com.panamamatrix;

import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import com.lmax.disruptor.BlockingWaitStrategy;

import java.util.concurrent.Executors;

public class MarketDataProducer {

    
    public static void main(String[] args) {
        int bufferSize = 1024;

        Disruptor<MarketDataEvent> disruptor =
                new Disruptor<>(
                        new MarketDataEventFactory(),
                        bufferSize,
                        Executors.defaultThreadFactory(),
                        ProducerType.SINGLE,
                        new BlockingWaitStrategy()
                );

        disruptor.handleEventsWith(new MarketDataConsumer());

        disruptor.start();

        RingBuffer<MarketDataEvent> ringBuffer =
                disruptor.getRingBuffer();

        publish(ringBuffer, "AAPL", 190.50);
        publish(ringBuffer, "GOOGL", 175.25);
        publish(ringBuffer, "MSFT", 425.75);
        publish(ringBuffer, "AMZN", 220.10);
        publish(ringBuffer, "NVDA", 145.80);

        disruptor.shutdown();
    }

    private static void publish(
            RingBuffer<MarketDataEvent> ringBuffer,
            String symbol,
            double price) {

        long sequence = ringBuffer.next();

        try {
            MarketDataEvent event = ringBuffer.get(sequence);
            event.set(symbol, price);
        } finally {
            ringBuffer.publish(sequence);
        }
    }
}


