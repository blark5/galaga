package io.github.myProject.view.renderers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.Viewport;
import java.util.Random;

public class StarfieldBackground {
    private final ShapeRenderer shapeRenderer;
    private final Viewport viewport;
    private final Random random;
    
    private final float[] starsX;
    private final float[] starsY;
    private final float[] starsSpeed; // Parallax speeds!

    public StarfieldBackground(Viewport viewport, int starCount) {
        this.viewport = viewport;
        this.shapeRenderer = new ShapeRenderer();
        this.random = new Random();

        starsX = new float[starCount];
        starsY = new float[starCount];
        starsSpeed = new float[starCount];
        
        for (int i = 0; i < starCount; i++) {
            starsX[i] = random.nextFloat() * viewport.getWorldWidth();
            starsY[i] = random.nextFloat() * viewport.getWorldHeight();
            starsSpeed[i] = 15f + (random.nextFloat() * 60f);
        }
    }

    public void render(float delta) {
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Point);
        shapeRenderer.setColor(Color.WHITE);
        
        for (int i = 0; i < starsX.length; i++) {
            starsY[i] -= starsSpeed[i] * delta;
            if (starsY[i] < 0) {
                starsY[i] = viewport.getWorldHeight();
                starsX[i] = random.nextFloat() * viewport.getWorldWidth();
            }
            shapeRenderer.point(starsX[i], starsY[i], 0);
        }
        
        shapeRenderer.end();
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
