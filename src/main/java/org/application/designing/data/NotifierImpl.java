package org.application.designing.data;

import org.application.designing.application.Notifier;

import java.util.UUID;

public class NotifierImpl implements Notifier {

    @Override
    public void sendMessage(UUID orderId, String message) {
        System.out.println("Message to order: " + orderId + " " + message);
    }
}
