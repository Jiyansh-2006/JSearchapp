package com.jsearch.search.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(
        name = "inverted_index",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_inverted_index_term_document",
                        columnNames = {"term_id", "document_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_inverted_index_term_document",
                        columnList = "term_id, document_id"
                )
        }
)
public class InvertedIndex {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "term_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_inverted_index_term")
    )
    private Term term;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "document_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_inverted_index_document")
    )
    private Document document;

    @Column(name = "term_frequency", nullable = false)
    private Integer termFrequency = 0;

    /**
     * Stores the positions of the term inside the document.
     *
     * MySQL supports JSON, not PostgreSQL JSONB.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
            name = "positions",
            columnDefinition = "json"
    )
    private List<Integer> positions;

    public InvertedIndex() {
    }

    public Long getId() {
        return id;
    }

    public Term getTerm() {
        return term;
    }

    public Document getDocument() {
        return document;
    }

    public Integer getTermFrequency() {
        return termFrequency;
    }

    public List<Integer> getPositions() {
        return positions;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTerm(Term term) {
        this.term = term;
    }

    public void setDocument(Document document) {
        this.document = document;
    }

    public void setTermFrequency(Integer termFrequency) {
        this.termFrequency = termFrequency;
    }

    public void setPositions(List<Integer> positions) {
        this.positions = positions;
    }
}