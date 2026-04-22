package io.github.myProject.model.factory;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EntityCreatorTest {

    @Test
    void testAbstractEntityCreatorStructure() {
        // Since EntityCreator is abstract and only has a single abstract method,
        // we use an anonymous subclass to verify the type system and existence.
        EntityCreator<String> dummyCreator = new EntityCreator<String>() {
            @Override
            public String create(String type, float x, float y) {
                return type + ":" + x + ":" + y;
            }
        };

        assertEquals("Test:10.0:20.0", dummyCreator.create("Test", 10.0f, 20.0f));
    }
}
