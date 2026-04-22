// File: io.github.myProject.util.Registry.java
package io.github.myProject.util;

import com.badlogic.gdx.utils.DelayedRemovalArray;
import io.github.myProject.util.events.RegistryListener;

import java.util.function.Consumer;

/**
 * A reactive container for managing game objects of a specific type.
 * Utilizes the Observer pattern via {@link RegistryListener} to notify external systems
 * when items are added or removed.
 * 
 * Underpinned by {@link DelayedRemovalArray} to allow safe item removal during 
 * active iteration loops.
 *
 * @param <T> The type of objects managed by this registry.
 */
public class Registry<T> {
    
    /** The underlying collection of items, supporting delayed removal during iteration. */
    private final DelayedRemovalArray<T> items = new DelayedRemovalArray<>();
    
    /** Registered listeners that receive notification on collection changes. */
    private final DelayedRemovalArray<RegistryListener<T>> listeners = new DelayedRemovalArray<>();

    /**
     * Adds a new item to the registry and notifies all listeners.
     * Prevents duplicate registration of the same object instance.
     * @param item The object to register.
     */
    public void register(T item) {
        if (!items.contains(item, true)) {
            items.add(item);
            for (RegistryListener<T> listener : listeners) {
                listener.onRegistered(item);
            }
        }
    }

    /**
     * Removes an item from the registry and notifies all listeners.
     * If called during a {@link #updateAll(Consumer)} block, the removal is queued 
     * until the iteration finishes.
     * @param item The object to unregister.
     */
    public void unregister(T item) {
        items.removeValue(item, true);
        for (RegistryListener<T> listener : listeners) {
            listener.onUnregistered(item);
        }
    }

    /**
     * Adds a listener to be notified of registration events.
     * @param listener The listener implementation.
     */
    public void addListener(RegistryListener<T> listener) {
        listeners.add(listener);
    }

    /**
     * Iterates over all current items in the registry and applies the provided action.
     * Wraps the loop in {@code begin()} and {@code end()} to ensure thread-safety 
     * for modifications made during iteration.
     * @param action The consumer logic to apply to each item.
     */
    public void updateAll(Consumer<T> action) {
        items.begin();
        for (int i = 0; i < items.size; i++) {
            action.accept(items.get(i));
        }
        items.end();
    }

    /**
     * Returns the underlying item collection.
     * @return The {@link DelayedRemovalArray} of managed items.
     */
    public DelayedRemovalArray<T> getItems() {
        return items;
    }
}