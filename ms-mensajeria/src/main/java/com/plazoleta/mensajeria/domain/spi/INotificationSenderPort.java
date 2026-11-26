package com.plazoleta.mensajeria.domain.spi;

public interface INotificationSenderPort {
    void sendMessage(String destinationPhone, String message);
}
