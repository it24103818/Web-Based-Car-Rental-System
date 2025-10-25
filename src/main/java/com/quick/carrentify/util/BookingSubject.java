package com.quick.carrentify.util;

// Observer Pattern: Subject interface for booking notifications
public interface BookingSubject {
    void addObserver(UserObserver observer);
    void removeObserver(UserObserver observer);
    void notifyObservers(Long userId, String message);
}