package io.github.myProject.controller.managers;

import com.badlogic.gdx.math.Vector2;
import io.github.myProject.model.level.FormationTile;
import io.github.myProject.util.GameConfig;


public class FormationManager {
    private final FormationTile[] tiles = new FormationTile[40];
    private final Vector2 anchor = new Vector2(200, 350);
    private final Vector2 velocity = new Vector2(50, 40);
    
    private final Vector2 cascadeOffset = new Vector2(0, 450);

    public FormationManager() {
        for (int i = 0; i < 40; i++) {
            int row = i / 10;
            int col = i % 10;
            String type = (row == 0) ? "BossGalaga" : (row == 1) ? "Butterfly" : "Bee";
            tiles[i] = new FormationTile(col * GameConfig.TILE_SIZE, (3 - row) * GameConfig.TILE_SIZE, type);
        }
    }

    public void update(float delta) {
        float alpha = 1.0f - (float) Math.pow(1.0f - 0.01f, delta * 60.0f);
        cascadeOffset.lerp(Vector2.Zero, alpha);

        anchor.add(velocity.x * delta, velocity.y * delta);

        if (anchor.x <= 0) {
            velocity.x = Math.abs(velocity.x);
        } else if (anchor.x + GameConfig.FORMATION_WIDTH >= GameConfig.WORLD_WIDTH) {
            velocity.x = -Math.abs(velocity.x);
        }

        if (anchor.y <= GameConfig.BOTTOM_PADDING) {
            velocity.y = Math.abs(velocity.y);
        } else if (anchor.y + GameConfig.FORMATION_HEIGHT >= GameConfig.TOP_PADDING) {
            velocity.y = -Math.abs(velocity.y);
        }
    }

    public void resetCascade() {
        cascadeOffset.set(0, 450);
    }

    public void getTileWorldPosition(FormationTile tile, Vector2 out) {
        out.set(anchor.x + tile.relX + cascadeOffset.x, anchor.y + tile.relY + cascadeOffset.y);
    }

    public FormationTile getAvailableTile(String type) {
        for (FormationTile t : tiles) {
            if (t.occupant == null && t.preferredType.equals(type)) return t;
        }
        return null;
    }

    public void freeSlot(FormationTile tile) {
        if (tile != null) {
            tile.occupant = null;
        }
    }

    public Vector2 getVelocity() { return velocity; }
    public FormationTile[] getTiles() { return tiles; }
}