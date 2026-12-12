package com.jsearch.search.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HashServiceTest {

    private HashService hashService;

    @BeforeEach
    void setUp() {
        hashService = new HashService();
    }

    @Test
    void shouldGenerateCorrectSha256Hash() {

        String result =
                hashService.sha256("hello");

        assertEquals(
                "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
                result
        );
    }

    @Test
    void shouldGenerate64CharacterHash() {

        String result =
                hashService.sha256("java");

        assertNotNull(result);
        assertEquals(64, result.length());
    }

    @Test
    void shouldReturnLowercaseHexadecimalHash() {

        String result =
                hashService.sha256("JSearch");

        assertTrue(
                result.matches("[0-9a-f]{64}")
        );
    }

    @Test
    void shouldProduceSameHashForSameInput() {

        String first =
                hashService.sha256("search engine");

        String second =
                hashService.sha256("search engine");

        assertEquals(first, second);
    }

    @Test
    void shouldProduceDifferentHashesForDifferentInputs() {

        String first =
                hashService.sha256("java");

        String second =
                hashService.sha256("python");

        assertNotEquals(first, second);
    }

    @Test
    void shouldHandleEmptyString() {

        String result =
                hashService.sha256("");

        assertEquals(
                "e3b0c44298fc1c149afbf4c8996fb924"
                        + "27ae41e4649b934ca495991b7852b855",
                result
        );
    }

    @Test
    void shouldRejectNullValue() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> hashService.sha256(null)
                );

        assertEquals(
                "Value cannot be null",
                exception.getMessage()
        );
    }

    @Test
    void shouldHandleWhitespace() {

        String result =
                hashService.sha256("   ");

        assertNotNull(result);
        assertEquals(64, result.length());
        assertTrue(
                result.matches("[0-9a-f]{64}")
        );
    }

    @Test
    void shouldBeCaseSensitive() {

        String lowerCase =
                hashService.sha256("java");

        String upperCase =
                hashService.sha256("JAVA");

        assertNotEquals(
                lowerCase,
                upperCase
        );
    }

    @Test
    void shouldHandleLongInput() {

        String value =
                "java ".repeat(1000);

        String result =
                hashService.sha256(value);

        assertNotNull(result);
        assertEquals(64, result.length());
        assertTrue(
                result.matches("[0-9a-f]{64}")
        );
    }

    @Test
    void shouldHandleUtf8Characters() {

        String result =
                hashService.sha256("café");

        assertNotNull(result);
        assertEquals(64, result.length());
        assertTrue(
                result.matches("[0-9a-f]{64}")
        );
    }

    @Test
    void shouldHashUrlCorrectly() {

        String result =
                hashService.sha256(
                        "https://example.com/page"
                );

        assertEquals(
                "3641c5f2274c5471278ab5bf1df6d1858d8aa392d85c51301abed2122a3c634f",
                result
        );
    }
}