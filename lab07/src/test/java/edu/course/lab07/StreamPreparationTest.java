package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class StreamPreparationTest {

    @Test
    void shouldFilterUpperCaseAndSortByLengthThenAlphabeticallyWithoutMutatingInput() {
        List<String> input = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> snapshotBefore = List.copyOf(input);

        List<String> result = StreamPreparation.normalizeAndSortNonBlank(input);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(snapshotBefore, input);
    }
}