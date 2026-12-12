package com.jsearch.search.service;

import com.jsearch.search.entity.Document;
import com.jsearch.search.entity.InvertedIndex;
import com.jsearch.search.entity.Term;
import com.jsearch.search.repository.DocumentRepository;
import com.jsearch.search.repository.InvertedIndexRepository;
import com.jsearch.search.repository.TermRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class IndexingService {

    private final DocumentRepository documentRepository;
    private final TermRepository termRepository;
    private final InvertedIndexRepository invertedIndexRepository;
    private final QueryParserService queryParserService;

    public IndexingService(
            TermRepository termRepository,
            InvertedIndexRepository invertedIndexRepository,
            QueryParserService queryParserService,
            DocumentRepository documentRepository
    ) {
        this.termRepository = termRepository;
        this.invertedIndexRepository = invertedIndexRepository;
        this.queryParserService = queryParserService;
        this.documentRepository = documentRepository;
    }

    @Transactional
    public void indexDocument(Document document) {

        if (document == null || document.getContent() == null) {
            return;
        }

        String textToIndex = document.getContent();
        if (document.getTitle() != null && !document.getTitle().isBlank()) {
            textToIndex = document.getTitle() + " " + document.getContent();
        }

        List<String> tokens =
                queryParserService.tokenize(textToIndex);

        Map<String, Integer> termFrequency =
                new HashMap<>();

        Map<String, List<Integer>> termPositions =
                new HashMap<>();

        for (int position = 0; position < tokens.size(); position++) {

            String token = tokens.get(position);

            termFrequency.merge(
                    token,
                    1,
                    Integer::sum
            );

            termPositions
                    .computeIfAbsent(
                            token,
                            key -> new ArrayList<>()
                    )
                    .add(position);
        }

        for (Map.Entry<String, Integer> entry :
                termFrequency.entrySet()) {

            String token = entry.getKey();

            Integer frequency =
                    entry.getValue();

            Term term =
                    termRepository
                            .findByTerm(token)
                            .orElseGet(() -> {

                                Term newTerm =
                                        new Term();

                                newTerm.setTerm(token);

                                newTerm.setDocumentFrequency(
                                        0L
                                );

                                return termRepository.save(
                                        newTerm
                                );
                            });

            Optional<InvertedIndex> existingIndex =
                    invertedIndexRepository
                            .findByTermIdAndDocumentId(
                                    term.getId(),
                                    document.getId()
                            );

            if (existingIndex.isPresent()) {
                continue;
            }

            InvertedIndex index =
                    new InvertedIndex();

            index.setTerm(term);

            index.setDocument(document);

            index.setTermFrequency(frequency);

            index.setPositions(
                    termPositions.get(token)
            );

            invertedIndexRepository.save(index);

            term.setDocumentFrequency(
                    term.getDocumentFrequency() + 1
            );

            termRepository.save(term);
        }
    }

    @Transactional
    public void reindexAll() {

        List<Document> documents =
                documentRepository.findAll();

        for (Document document : documents) {
            indexDocument(document);
        }
    }
}
