package edu.course.lab06;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class RepositoryTest {

    @Test
    void shouldSaveFindUpdateAndDeleteItemsInInsertionOrder() {
        Repository<String, Observation> repo = new Repository<>();
        Observation first = new Observation("id-1", "NEW", "camera", 32);
        Observation second = new Observation("id-2", "DONE", "lidar", 64);

        repo.save(first.getId(), first);
        repo.save(second.getId(), second);

        assertEquals(2, repo.size());
        assertEquals(Optional.of(first), repo.findById("id-1"));
        assertEquals(List.of(first, second), repo.findAll());

        Observation updatedFirst = new Observation("id-1", "DONE", "camera", 32);
        repo.save(updatedFirst.getId(), updatedFirst);
        assertEquals(Optional.of(updatedFirst), repo.findById("id-1"));
        assertEquals(2, repo.size());

        assertTrue(repo.deleteById("id-2"));
        assertFalse(repo.deleteById("id-2"));
        assertEquals(1, repo.size());
    }
}