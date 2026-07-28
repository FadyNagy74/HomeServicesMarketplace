package com.homeservices.notification.rabbitmq;

import com.rabbitmq.client.DeliverCallback;

public interface IReceive {
    public boolean basicReceive(String queueName, DeliverCallback deliverCallback);
    public boolean workerReceive(String queueName, DeliverCallback deliverCallback);
    public boolean subscriberReceive(String exchangeName, DeliverCallback deliverCallback);
}
