package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public final class Stack<T> {
    private final List<T> elements = new ArrayList<>();

    public void push(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Элемент стека не может быть null");
        }
        elements.add(value);
    }

    public T pop() {
        if (isEmpty()) {
            throw new NoSuchElementException("Стек пуст: невозможно выполнить pop");
        }
        return elements.remove(elements.size() - 1);
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Стек пуст: невозможно выполнить peek");
        }
        return elements.get(elements.size() - 1);
    }

    public int size() {
        return elements.size();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }
}