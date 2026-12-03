package com.example.demo.audit;

import com.example.common.dto.ModificationDto;
import com.example.demo.entity.Modification;
import com.example.demo.mapper.ModificationMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ModificationAuditService {
    private final EntityManager entityManager;
    private final ModificationMapper mapper;

    @Transactional(readOnly = true)
    public List<ModificationHistoryEntry> history(long id) {
        AuditReader reader = AuditReaderFactory.get(entityManager);
        List<Number> revisions = reader.getRevisions(Modification.class, id);
        if (revisions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No audit history for modification " + id);
        }
        return revisions.stream().map(revision -> {
            Modification state = reader.find(Modification.class, id, revision);
            CatalogRevision metadata = reader.findRevision(CatalogRevision.class, revision);
            return new ModificationHistoryEntry(revision.intValue(), Instant.ofEpochMilli(metadata.getTimestamp()),
                    metadata.getUsername(), state == null ? null : mapper.toDto(state));
        }).toList();
    }

    public record ModificationHistoryEntry(int revision, Instant changedAt, String changedBy, ModificationDto state) { }
}
