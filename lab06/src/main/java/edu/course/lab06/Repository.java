package edu.course.lab06;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class Repository<ID, T> {
    private final Map<ID, T> storage = new LinkedHashMap<>();

    public void save(ID id, T item) {
        Objects.requireNonNull(id, "Идентификатор не может быть null");
        Objects.requireNonNull(item, "Объект не может быть null");
        storage.put(id, item);
    }

    public Optional<T> findById(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    public boolean deleteById(ID id) {
        if (id == null) {
            return false;
        }
        return storage.remove(id) != null;
    }

    public int size() {
        return storage.size();
    }
}