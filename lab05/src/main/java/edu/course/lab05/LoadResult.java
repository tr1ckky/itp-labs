package edu.course.lab05;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class LoadResult<T> {
    private final List<T> items;
    private final List<ValidationError> errors;

    public LoadResult(List<T> items, List<ValidationError> errors) {
        Objects.requireNonNull(items, "items must not be null");
        Objects.requireNonNull(errors, "errors must not be null");
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.errors = Collections.unmodifiableList(new ArrayList<>(errors));
    }

    public List<T> getItems() {
        return items;
    }

    public List<ValidationError> getErrors() {
        return errors;
    }
}