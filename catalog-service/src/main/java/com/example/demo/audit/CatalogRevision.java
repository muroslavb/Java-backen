package com.example.demo.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import org.hibernate.envers.RevisionEntity;
import org.hibernate.envers.RevisionNumber;
import org.hibernate.envers.RevisionTimestamp;

@Entity
@Table(name = "revinfo")
@RevisionEntity(CatalogRevisionListener.class)
public class CatalogRevision {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "catalog_revision_seq")
    @SequenceGenerator(name = "catalog_revision_seq", sequenceName = "revinfo_seq", allocationSize = 1)
    @RevisionNumber
    @Column(name = "rev", nullable = false)
    private int id;

    @RevisionTimestamp
    @Column(name = "revtstmp", nullable = false)
    private long timestamp;

    @Column(name = "username", nullable = false, length = 150)
    private String username;

    public int getId() { return id; }
    public long getTimestamp() { return timestamp; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
