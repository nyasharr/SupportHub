package com.caseapp.repository;

import com.caseapp.entity.KnowledgeArticle;
import com.caseapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeArticleRepository extends JpaRepository<KnowledgeArticle, Long> {

    List<KnowledgeArticle> findByIsPublishedTrue();

    List<KnowledgeArticle> findByCreatedBy(User createdBy);
}

