package edu.course.lab06;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

class BoxTest {

    @Test
    void shouldStoreAndReturnStringWithoutCasting() {
        Box<String> stringBox = new Box<>();
        assertNull(stringBox.get());

        stringBox.set("модель-v1");
        String value = stringBox.get();

        assertEquals("модель-v1", value);
        // Некомпилируемая строка (оставлена в комментарии по условию): stringBox.set(42);
    }

    @Test
    void shouldStoreAndReturnIntegerWithConstructorAndSetter() {
        Box<Integer> integerBox = new Box<>(10);
        assertEquals(10, integerBox.get());

        integerBox.set(25);
        assertEquals(25, integerBox.get());
    }
}