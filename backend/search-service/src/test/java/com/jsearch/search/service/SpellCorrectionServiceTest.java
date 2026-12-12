package com.jsearch.search.service;

import com.jsearch.search.entity.Term;
import com.jsearch.search.repository.TermRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SpellCorrectionServiceTest {

    @Mock
    private TermRepository termRepository;

    private SpellCorrectionService spellCorrectionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        spellCorrectionService =
                new SpellCorrectionService(termRepository);
    }

    @Test
    void shouldReturnNullForNullWord() {

        String result =
                spellCorrectionService.correctWord(null);

        assertNull(result);

        verifyNoInteractions(termRepository);
    }

    @Test
    void shouldReturnBlankWordForBlankInput() {

        String result =
                spellCorrectionService.correctWord("   ");

        assertEquals("   ", result);

        verifyNoInteractions(termRepository);
    }

    @Test
    void shouldNormalizeWordToLowercase() {

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.of(createTerm("java", 10)));

        String result =
                spellCorrectionService.correctWord("JAVA");

        assertEquals("java", result);

        verify(termRepository)
                .findByTerm("java");
    }

    @Test
    void shouldTrimWhitespaceAndNormalizeWord() {

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.of(createTerm("java", 10)));

        String result =
                spellCorrectionService.correctWord(
                        "  Java  "
                );

        assertEquals("java", result);

        verify(termRepository)
                .findByTerm("java");
    }

    @Test
    void shouldReturnExactMatchImmediately() {

        Term javaTerm =
                createTerm("java", 50);

        when(termRepository.findByTerm("java"))
                .thenReturn(Optional.of(javaTerm));

        String result =
                spellCorrectionService.correctWord(
                        "java"
                );

        assertEquals("java", result);

        verify(termRepository)
                .findByTerm("java");

        verify(
                termRepository,
                never()
        ).findCandidatesForSpellCorrection(
                anyInt(),
                anyInt(),
                any(PageRequest.class)
        );
    }

    @Test
    void shouldCorrectSimpleTypo() {

        when(termRepository.findByTerm("javva"))
                .thenReturn(Optional.empty());

        Term javaTerm =
                createTerm("java", 20);

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of(javaTerm));

        String result =
                spellCorrectionService.correctWord(
                        "javva"
                );

        assertEquals("java", result);
    }

    @Test
    void shouldCorrectMisspelledSpring() {

        when(termRepository.findByTerm("sprng"))
                .thenReturn(Optional.empty());

        Term springTerm =
                createTerm("spring", 30);

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of(springTerm));

        String result =
                spellCorrectionService.correctWord(
                        "sprng"
                );

        assertEquals("spring", result);
    }

    @Test
    void shouldChooseCandidateWithSmallerEditDistance() {

        when(termRepository.findByTerm("javas"))
                .thenReturn(Optional.empty());

        Term javaTerm =
                createTerm("java", 100);

        Term javascriptTerm =
                createTerm("javascript", 200);

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(
                List.of(
                        javascriptTerm,
                        javaTerm
                )
        );

        String result =
                spellCorrectionService.correctWord(
                        "javas"
                );

        assertEquals("java", result);
    }

    @Test
    void shouldPreferHigherDocumentFrequencyWhenDistanceIsEqual() {

        when(termRepository.findByTerm("jave"))
                .thenReturn(Optional.empty());

        Term javaTerm =
                createTerm("java", 100);

        Term caveTerm =
                createTerm("cave", 10);

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(
                List.of(
                        caveTerm,
                        javaTerm
                )
        );

        String result =
                spellCorrectionService.correctWord(
                        "jave"
                );

        assertEquals("java", result);
    }

    @Test
    void shouldReturnNormalizedWordWhenNoCandidateIsCloseEnough() {

        when(termRepository.findByTerm("xyzabc"))
                .thenReturn(Optional.empty());

        Term javaTerm =
                createTerm("java", 100);

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of(javaTerm));

        String result =
                spellCorrectionService.correctWord(
                        "xyzabc"
                );

        assertEquals("xyzabc", result);
    }

    @Test
    void shouldIgnoreCandidateWithNullTerm() {

        when(termRepository.findByTerm("javva"))
                .thenReturn(Optional.empty());

        Term invalidTerm =
                new Term();

        invalidTerm.setTerm(null);
        invalidTerm.setDocumentFrequency(100L);

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of(invalidTerm));

        String result =
                spellCorrectionService.correctWord(
                        "javva"
                );

        assertEquals("javva", result);
    }

    @Test
    void shouldIgnoreCandidateWithBlankTerm() {

        when(termRepository.findByTerm("javva"))
                .thenReturn(Optional.empty());

        Term invalidTerm =
                new Term();

        invalidTerm.setTerm("   ");
        invalidTerm.setDocumentFrequency(100L);

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of(invalidTerm));

        String result =
                spellCorrectionService.correctWord(
                        "javva"
                );

        assertEquals("javva", result);
    }

    @Test
    void shouldHandleEmptyCandidateList() {

        when(termRepository.findByTerm("javva"))
                .thenReturn(Optional.empty());

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of());

        String result =
                spellCorrectionService.correctWord(
                        "javva"
                );

        assertEquals("javva", result);
    }

    @Test
    void shouldUseCorrectCandidateLengthRangeForFiveCharacterWord() {

        when(termRepository.findByTerm("javva"))
                .thenReturn(Optional.empty());

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of());

        spellCorrectionService.correctWord("javva");

        ArgumentCaptor<Integer> minLengthCaptor =
                ArgumentCaptor.forClass(Integer.class);

        ArgumentCaptor<Integer> maxLengthCaptor =
                ArgumentCaptor.forClass(Integer.class);

        verify(termRepository)
                .findCandidatesForSpellCorrection(
                        minLengthCaptor.capture(),
                        maxLengthCaptor.capture(),
                        eq(PageRequest.of(0, 100))
                );

        assertEquals(
                2,
                minLengthCaptor.getValue()
        );

        assertEquals(
                8,
                maxLengthCaptor.getValue()
        );
    }

    @Test
    void shouldUseMinimumCandidateLengthOfOne() {

        when(termRepository.findByTerm("ab"))
                .thenReturn(Optional.empty());

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of());

        spellCorrectionService.correctWord("ab");

        ArgumentCaptor<Integer> minLengthCaptor =
                ArgumentCaptor.forClass(Integer.class);

        ArgumentCaptor<Integer> maxLengthCaptor =
                ArgumentCaptor.forClass(Integer.class);

        verify(termRepository)
                .findCandidatesForSpellCorrection(
                        minLengthCaptor.capture(),
                        maxLengthCaptor.capture(),
                        eq(PageRequest.of(0, 100))
                );

        assertEquals(
                1,
                minLengthCaptor.getValue()
        );

        assertEquals(
                5,
                maxLengthCaptor.getValue()
        );
    }

    @Test
    void shouldRequestAtMostOneHundredCandidates() {

        when(termRepository.findByTerm("javva"))
                .thenReturn(Optional.empty());

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of());

        spellCorrectionService.correctWord("javva");

        verify(termRepository)
                .findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        eq(PageRequest.of(0, 100))
                );
    }

    @Test
    void shouldCorrectThreeCharacterWordWithOneEdit() {

        when(termRepository.findByTerm("jav"))
                .thenReturn(Optional.empty());

        Term javaTerm =
                createTerm("java", 20);

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of(javaTerm));

        String result =
                spellCorrectionService.correctWord("jav");

        assertEquals("java", result);
    }

    @Test
    void shouldAllowTwoEditsForSixCharacterWord() {

        when(termRepository.findByTerm("sprngg"))
                .thenReturn(Optional.empty());

        Term springTerm =
                createTerm("spring", 20);

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of(springTerm));

        String result =
                spellCorrectionService.correctWord(
                        "sprngg"
                );

        assertEquals("spring", result);
    }

    @Test
    void shouldNotCorrectWhenEditDistanceExceedsAllowedLimit() {

        when(termRepository.findByTerm("abcdef"))
                .thenReturn(Optional.empty());

        Term javaTerm =
                createTerm("java", 100);

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of(javaTerm));

        String result =
                spellCorrectionService.correctWord(
                        "abcdef"
                );

        assertEquals("abcdef", result);
    }

    @Test
    void shouldCompareCandidateCaseInsensitively() {

        when(termRepository.findByTerm("javva"))
                .thenReturn(Optional.empty());

        Term javaTerm =
                createTerm("JAVA", 20);

        when(
                termRepository.findCandidatesForSpellCorrection(
                        anyInt(),
                        anyInt(),
                        any(PageRequest.class)
                )
        ).thenReturn(List.of(javaTerm));

        String result =
                spellCorrectionService.correctWord(
                        "javva"
                );

        assertEquals("java", result);
    }

    private Term createTerm(
            String term,
            long documentFrequency
    ) {

        Term result = new Term();

        result.setTerm(term);
        result.setDocumentFrequency(
                documentFrequency
        );

        return result;
    }
}