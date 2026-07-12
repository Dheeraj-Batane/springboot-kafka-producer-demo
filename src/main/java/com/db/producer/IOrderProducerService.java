package com.db.producer;

public interface IOrderProducerService {
    void sendWithKey(Order order);
    void sendWithoutKey(Order order);
}
