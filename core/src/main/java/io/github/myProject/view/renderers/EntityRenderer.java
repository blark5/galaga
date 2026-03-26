// io/github/myProject/view/renderers/EntityRenderer.java
package io.github.myProject.view.renderers;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.entities.Bee;

public class EntityRenderer {
    public void draw(GameEntity entity, ShapeRenderer renderer) {
        renderer.begin(ShapeRenderer.ShapeType.Filled);
        if (entity instanceof Bee) renderer.setColor(1, 0, 0, 1);
        else renderer.setColor(0, 1, 0, 1);
        renderer.rect(entity.getPosition().x, entity.getPosition().y, 20, 20);
        renderer.end();
    }
}