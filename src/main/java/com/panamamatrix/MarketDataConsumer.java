package com.panamamatrix;

import com.lmax.disruptor.EventHandler;
public class MarketDataConsumer implements EventHandler<MarketDataEvent> {

    @Override
    public void onEvent(
            MarketDataEvent event,
            long sequence,
            boolean endOfBatch) {

        System.out.println(
            "Market Data Received: "
            + event.getSymbol()
            + " | Price: "
            + event.getPrice()
        );
    }
}





