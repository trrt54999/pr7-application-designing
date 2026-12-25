package org.application.designing.application;

import java.util.UUID;

public interface Notifier {
    void sendMessage(UUID orderId, String message);
}
