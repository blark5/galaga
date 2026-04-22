package io.github.myProject.util.events;

/**
 * Custom generic listener used specifically for tracking lifecycle events 
 * within the {@link io.github.myProject.util.Registry}.
 * 
 * @param <T> The type of item being managed by the registry.
 */
public interface RegistryListener<T> {
    /**
     * Triggered when a new item is successfully added to the registry.
     * @param item The newly registered object.
     */
    void onRegistered(T item);

    /**
     * Triggered when an item is removed (unregistered) from the registry.
     * @param item The object being removed.
     */
    void onUnregistered(T item);
}