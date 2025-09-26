package com.researchhub.repository;

import com.researchhub.entity.Paper;
import com.researchhub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaperRepository extends JpaRepository<Paper, Long> {
    
    List<Paper> findByAuthor(User author);
    
    List<Paper> findByAuthorId(Long authorId);
    
    List<Paper> findByStatus(Paper.Status status);
    
    @Query("SELECT p FROM Paper p WHERE p.author.id = :authorId AND p.status = :status")
    List<Paper> findByAuthorIdAndStatus(@Param("authorId") Long authorId, @Param("status") Paper.Status status);
    
    @Query("SELECT COUNT(p) FROM Paper p WHERE p.status = :status")
    long countByStatus(@Param("status") Paper.Status status);
    
    @Query("SELECT p FROM Paper p WHERE p.title LIKE %:searchTerm% OR p.abstractText LIKE %:searchTerm%")
    List<Paper> findByTitleOrAbstractContaining(@Param("searchTerm") String searchTerm);
}


