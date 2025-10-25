package com.quick.carrentify.util;

// Observer Pattern: Observer interface for receiving notifications
public interface UserObserver {
    void update(Long userId, String message);
}
