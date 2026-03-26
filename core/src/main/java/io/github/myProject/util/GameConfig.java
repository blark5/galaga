    package io.github.myProject.util;

    /**
     * Centralized configuration for game rules and physical constants.
     * This ensures that changing the game world size requires only one edit.
     */
    public final class GameConfig {

        private GameConfig() {}

        public static final float WORLD_WIDTH = 800f;
        public static final float WORLD_HEIGHT = 600f;
        public static final float TOP_PADDING = 550f;
        public static final float BOTTOM_PADDING = 200f;
        public static final float FORMATION_WIDTH = 400f;
        public static final float FORMATION_HEIGHT = 160f;
        public static final float TILE_SIZE = 40f;
        public static final float PLAYER_WIDTH = 40f;
        public static final float PLAYER_HEIGHT = 40f;
        public static final float PLAYER_SPEED = 300f;


    }