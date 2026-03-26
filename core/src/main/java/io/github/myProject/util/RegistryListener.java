package io.github.myProject.util;

/**
 * Custom generic listener to handle events when objects enter/leave the registry.
 */
public interface RegistryListener<T> {
    void onRegistered(T item);
    void onUnregistered(T item);
}