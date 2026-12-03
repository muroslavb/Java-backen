package com.example.demo.audit;

import com.example.demo.config.AuditingConfig;
import org.hibernate.envers.RevisionListener;

public class CatalogRevisionListener implements RevisionListener {
    @Override
    public void newRevision(Object revisionEntity) {
        ((CatalogRevision) revisionEntity).setUsername(AuditingConfig.currentActor());
    }
}
