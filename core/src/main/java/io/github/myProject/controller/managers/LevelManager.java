package io.github.myProject.controller.managers;

public class LevelManager {

}
//// Inside LevelManager.update(delta)
//diveTimer -= delta;
//if (diveTimer <= 0) {
//    diveTimer = MathUtils.random(minDiveInterval, maxDiveInterval);
//
//    FormationTile tile = pickRandomOccupiedBee();
//    if (tile != null) {
//        Enemy bee = (Enemy) tile.getOccupant();
//        tile.clearOccupant();
//        bee.setStrategy(new DiveStrategy(bee.getPosition(), playerRef));
//    }
//}
//
/// / When DiveStrategy signals it's done (via a callback or a isDone() flag):
//tile.setOccupant(bee);
//bee.setStrategy(new ReturnStrategy(tile, 180f)); // lerp back at 180 px/s
//// When ReturnStrategy reaches the tile, swap to FormationStrategy