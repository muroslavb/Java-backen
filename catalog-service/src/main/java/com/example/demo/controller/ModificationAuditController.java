package com.example.demo.controller;

import com.example.demo.audit.ModificationAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/audit/modifications")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ModificationAuditController {
    private final ModificationAuditService auditService;

    @GetMapping("/{id}")
    public List<ModificationAuditService.ModificationHistoryEntry> history(@PathVariable long id) {
        return auditService.history(id);
    }
}
