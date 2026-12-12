package com.jsearch.search.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "terms",
        indexes = {
                @Index(name = "idx_terms_term", columnList = "term")
        }
)
public class Term {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255, unique = true)
    private String term;

    @Column(name = "document_frequency", nullable = false)
    private Long documentFrequency = 0L;

    public Term() {
    }

    public Long getId() {
        return id;
    }

    public String getTerm() {
        return term;
    }

    public Long getDocumentFrequency() {
        return documentFrequency;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTerm(String term) {
        this.term = term;
    }

    public void setDocumentFrequency(Long documentFrequency) {
        this.documentFrequency = documentFrequency;
    }
}