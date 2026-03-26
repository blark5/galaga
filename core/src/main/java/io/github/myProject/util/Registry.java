// File: io.github.myProject.util.Registry.java
package io.github.myProject.util;

import com.badlogic.gdx.utils.DelayedRemovalArray;
import java.util.function.Consumer;

public class Registry<T> {
    // DelayedRemovalArray prevents crashes when removing items during a loop
    private final DelayedRemovalArray<T> items = new DelayedRemovalArray<>();
    private final DelayedRemovalArray<RegistryListener<T>> listeners = new DelayedRemovalArray<>();

    public void register(T item) {
        if (!items.contains(item, true)) {
            items.add(item);
            for (RegistryListener<T> listener : listeners) {
                listener.onRegistered(item);
            }
        }
    }

    public void unregister(T item) {
        items.removeValue(item, true);
        for (RegistryListener<T> listener : listeners) {
            listener.onUnregistered(item);
        }
    }

    public void addListener(RegistryListener<T> listener) {
        listeners.add(listener);
    }

    /**
     * Satisfies the Lambda requirement by accepting a Consumer.
     * Uses begin/end to safely handle removals during iteration.
     */
    public void updateAll(Consumer<T> action) {
        items.begin();
        for (int i = 0; i < items.size; i++) {
            action.accept(items.get(i));
        }
        items.end();
    }

    public DelayedRemovalArray<T> getItems() {
        return items;
    }
}