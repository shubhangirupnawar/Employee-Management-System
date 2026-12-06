package com.practice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PracticeProgramsTest {

    @Test
    void palindromeAndStringImmutability() {
        assertTrue(StringPrograms.isPalindrome("Madam"));
        assertTrue(StringPrograms.isPalindrome("A man, a plan, a canal: Panama"));
        assertFalse(StringPrograms.isPalindrome("Servlet"));
        assertTrue(StringPrograms.demonstrateImmutability());
        assertEquals("avaJ", StringPrograms.reverseWithBuilder("Java"));
    }

    @Test
    void arraySortingAndMissingNumber() {
        int[] a1 = {5, 1, 4, 2, 8};
        ArrayPrograms.bubbleSort(a1);
        assertArrayEquals(new int[]{1, 2, 4, 5, 8}, a1);

        int[] a2 = {64, 25, 12, 22, 11};
        ArrayPrograms.selectionSort(a2);
        assertArrayEquals(new int[]{11, 12, 22, 25, 64}, a2);

        assertEquals(4, ArrayPrograms.findMissingNumber(new int[]{1, 2, 3, 5, 6}, 6));
    }

    @Test
    void listSetAndMapOperations() {
        List<String> unique = CollectionsDemo.deduplicatePreservingOrder(List.of("Java", "SQL", "Java", "Spring"));
        assertEquals(List.of("Java", "SQL", "Spring"), unique);

        Map<String, Integer> freq = CollectionsDemo.wordFrequency(List.of("Java", "java", "JDBC"));
        assertEquals(2, freq.get("java"));
        assertEquals(1, freq.get("jdbc"));
    }

    @Test
    void customCheckedException() throws Exception {
        ExceptionDemo.validateEmployeeAge(25);
        assertThrows(ExceptionDemo.InvalidAgeException.class, () -> ExceptionDemo.validateEmployeeAge(15));
    }

    @Test
    void multithreadingAndExecutorService() throws Exception {
        int total = ThreadDemo.runConcurrentIncrements(4, 500);
        assertEquals(2000, total);
        assertEquals("DONE", ThreadDemo.submitTask(() -> "DONE"));
    }

    @Test
    void fileWriteAndRead(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("employees.txt");
        List<String> input = List.of("Aarav,Engineering", "Sneha,Engineering");
        FileReadWriteDemo.writeLines(file, input);
        assertEquals(input, FileReadWriteDemo.readLines(file));
    }
}
