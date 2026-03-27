// io/github/myProject/controller/managers/FormationManager.java
package io.github.myProject.controller.managers.formation;

import com.badlogic.gdx.math.Vector2;
import io.github.myProject.util.GameConfig;

/**
 * Manages the formation anchor and DVD-bounce behavior.
 * Coordinate math: WorldPos = Anchor + RelativeTilePos.
 */
public class FormationManager {
    private final FormationTile[] tiles = new FormationTile[40];
    private final Vector2 anchor = new Vector2(200, 350);
    private final Vector2 velocity = new Vector2(100, 80);

    public FormationManager() {
        // Initialize 4 rows of 10
        for (int i = 0; i < 40; i++) {
            int row = i / 10;
            int col = i % 10;
            String type = (row == 0) ? "BossGalaga" : (row == 1) ? "Butterfly" : "Bee";
            // Row 0 is highest Y (relative to anchor). We subtract to keep Bosses on top.
            tiles[i] = new FormationTile(col * GameConfig.TILE_SIZE, (3 - row) * GameConfig.TILE_SIZE, type);
        }
    }

    public void update(float delta) {
        anchor.add(velocity.x * delta, velocity.y * delta);

        // DVD Bounce Logic constrained by paddings
        if (anchor.x <= 0 || anchor.x + GameConfig.FORMATION_WIDTH >= GameConfig.WORLD_WIDTH) velocity.x *= -1;
        if (anchor.y <= GameConfig.BOTTOM_PADDING || anchor.y + GameConfig.FORMATION_HEIGHT >= GameConfig.TOP_PADDING) velocity.y *= -1;
    }

    public void getTileWorldPosition(FormationTile tile, Vector2 out) {
        out.set(anchor.x + tile.relX, anchor.y + tile.relY);}

    public FormationTile getAvailableTile(String type) {
        for (FormationTile t : tiles) {
            if (t.occupant == null && t.preferredType.equals(type)) return t;
        }
        return null;
    }
    public FormationTile[] getTiles() { return tiles; }
}