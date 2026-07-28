package com.homeservices.professional.rabbitmq;

public interface ISend {
    public boolean basicSend(String queueName, String message);
    public boolean taskSend(String queueName, String message);
    public boolean publisherSend(String exchangeName, String message);
}
