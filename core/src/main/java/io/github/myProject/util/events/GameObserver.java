// io/github/myProject/controller/managers/GameObserver.java
package io.github.myProject.util.events;

/** TO BE IMPLEMENTED : Observer Pattern: Notifies UI of state changes. */
public interface GameObserver {
    void onNotify(String event);
}