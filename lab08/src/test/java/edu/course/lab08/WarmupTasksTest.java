package edu.course.lab08;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class WarmupTasksTest {

    @Test
    void shouldReturnValuesInSubmissionOrder() throws InterruptedException {
        List<Integer> result = WarmupTasks.runFixedPoolWarmup();
        assertEquals(List.of(10, 20, 30), result);
    }
}