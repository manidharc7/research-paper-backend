package com.researchhub.controller;

import com.researchhub.dto.PaperRequest;
import com.researchhub.entity.Paper;
import com.researchhub.service.PaperService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/papers")
@CrossOrigin(origins = "*")
public class PaperController {

    @Autowired
    private PaperService paperService;

    @PostMapping
    public ResponseEntity<Paper> createPaper(
            @Valid @RequestPart("paper") PaperRequest paperRequest,
            @RequestPart(value = "file", required = false) MultipartFile file,
            Authentication authentication) {
        
        Long authorId = ((com.researchhub.entity.User) authentication.getPrincipal()).getId();
        Paper paper = paperService.createPaper(paperRequest, authorId, file);
        return ResponseEntity.ok(paper);
    }

    @GetMapping
    public ResponseEntity<List<Paper>> getAllPapers() {
        List<Paper> papers = paperService.getAllPapers();
        return ResponseEntity.ok(papers);
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<Paper>> getPapersByAuthor(@PathVariable Long authorId) {
        List<Paper> papers = paperService.getPapersByAuthor(authorId);
        return ResponseEntity.ok(papers);
    }

    @GetMapping("/my-papers")
    public ResponseEntity<List<Paper>> getMyPapers(Authentication authentication) {
        Long authorId = ((com.researchhub.entity.User) authentication.getPrincipal()).getId();
        List<Paper> papers = paperService.getPapersByAuthor(authorId);
        return ResponseEntity.ok(papers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Paper> getPaperById(@PathVariable Long id) {
        Paper paper = paperService.getPaperById(id);
        return ResponseEntity.ok(paper);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Paper> updatePaper(
            @PathVariable Long id,
            @Valid @RequestBody PaperRequest paperRequest,
            Authentication authentication) {
        
        Long authorId = ((com.researchhub.entity.User) authentication.getPrincipal()).getId();
        Paper paper = paperService.getPaperById(id);
        
        // Check if user is the author or admin
        if (!paper.getAuthor().getId().equals(authorId) && 
            !authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).build();
        }
        
        Paper updatedPaper = paperService.updatePaper(id, paperRequest);
        return ResponseEntity.ok(updatedPaper);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaper(@PathVariable Long id, Authentication authentication) {
        Long authorId = ((com.researchhub.entity.User) authentication.getPrincipal()).getId();
        Paper paper = paperService.getPaperById(id);
        
        // Check if user is the author or admin
        if (!paper.getAuthor().getId().equals(authorId) && 
            !authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).build();
        }
        
        paperService.deletePaper(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Paper>> getPapersByStatus(@PathVariable Paper.Status status) {
        List<Paper> papers = paperService.getPapersByStatus(status);
        return ResponseEntity.ok(papers);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Paper>> searchPapers(@RequestParam String q) {
        List<Paper> papers = paperService.searchPapers(q);
        return ResponseEntity.ok(papers);
    }
}
