package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StackTest {

    @Test
    void shouldStartEmptyAndReportSize() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void shouldPushPeekAndPopStringsInLifoOrder() {
        Stack<String> stack = new Stack<>();
        stack.push("первый");
        stack.push("второй");

        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
        assertEquals("второй", stack.peek());
        assertEquals(2, stack.size());

        assertEquals("второй", stack.pop());
        assertEquals("первый", stack.pop());
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void shouldWorkWithIntegerType() {
        Stack<Integer> numbers = new Stack<>();
        numbers.push(100);
        numbers.push(200);

        assertEquals(200, numbers.pop());
        assertEquals(100, numbers.peek());
        assertEquals(1, numbers.size());
    }

    @Test
    void shouldThrowIllegalArgumentExceptionOnNullPush() {
        Stack<String> stack = new Stack<>();
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
    }

    @Test
    void shouldThrowNoSuchElementExceptionWhenPopOrPeekOnEmptyStack() {
        Stack<String> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, stack::pop);
        assertThrows(NoSuchElementException.class, stack::peek);
    }
}