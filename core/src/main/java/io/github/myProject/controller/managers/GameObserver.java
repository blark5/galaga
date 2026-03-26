// io/github/myProject/controller/managers/GameObserver.java
package io.github.myProject.controller.managers;

/** Observer Pattern: Notifies UI of state changes. */
public interface GameObserver {
    void onNotify(String event);
}