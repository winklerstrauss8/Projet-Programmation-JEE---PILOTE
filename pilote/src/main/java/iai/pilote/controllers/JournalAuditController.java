package iai.pilote.controllers;

import iai.pilote.models.JournalAudit;
import iai.pilote.repositories.JournalAuditRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit")
public class JournalAuditController {

    private final JournalAuditRepository journalAuditRepository;

    public JournalAuditController(JournalAuditRepository journalAuditRepository) {
        this.journalAuditRepository = journalAuditRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('DIRECTION')")
    public ResponseEntity<Page<JournalAudit>> consulter(
            @RequestParam(required = false) String typeObjet,
            @PageableDefault(size = 20, sort = "dateHeure", direction = Sort.Direction.DESC) Pageable pageable) {

        if (typeObjet != null && !typeObjet.isBlank()) {
            return ResponseEntity.ok(journalAuditRepository.findByTypeObjet(typeObjet, pageable));
        }
        return ResponseEntity.ok(journalAuditRepository.findAll(pageable));
    }
}
