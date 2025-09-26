package com.researchhub.service;

import com.researchhub.dto.PaperRequest;
import com.researchhub.entity.Paper;
import com.researchhub.entity.User;
import com.researchhub.repository.PaperRepository;
import com.researchhub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
public class PaperService {

    @Autowired
    private PaperRepository paperRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    private final String uploadDir = "uploads/";

    public Paper createPaper(PaperRequest paperRequest, Long authorId, MultipartFile file) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("Author not found"));

        Paper paper = new Paper();
        paper.setTitle(paperRequest.getTitle());
        paper.setAbstractText(paperRequest.getAbstractText());
        paper.setAuthor(author);
        paper.setStatus(Paper.Status.SUBMITTED);

        if (file != null && !file.isEmpty()) {
            String fileName = saveFile(file);
            paper.setFileName(fileName);
            paper.setFilePath(uploadDir + fileName);
        }

        return paperRepository.save(paper);
    }

    public List<Paper> getAllPapers() {
        return paperRepository.findAll();
    }

    public List<Paper> getPapersByAuthor(Long authorId) {
        return paperRepository.findByAuthorId(authorId);
    }

    public Paper getPaperById(Long id) {
        return paperRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Paper not found with id: " + id));
    }

    public Paper updatePaper(Long id, PaperRequest paperRequest) {
        Paper paper = getPaperById(id);
        paper.setTitle(paperRequest.getTitle());
        paper.setAbstractText(paperRequest.getAbstractText());
        return paperRepository.save(paper);
    }

    public void deletePaper(Long id) {
        paperRepository.deleteById(id);
    }

    public List<Paper> getPapersByStatus(Paper.Status status) {
        return paperRepository.findByStatus(status);
    }

    public long getPaperCountByStatus(Paper.Status status) {
        return paperRepository.countByStatus(status);
    }

    public List<Paper> searchPapers(String searchTerm) {
        return paperRepository.findByTitleOrAbstractContaining(searchTerm);
    }

    private String saveFile(MultipartFile file) {
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + e.getMessage());
        }
    }
}
