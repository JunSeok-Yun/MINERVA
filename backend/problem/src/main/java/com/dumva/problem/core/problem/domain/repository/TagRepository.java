package com.dumva.problem.core.problem.domain.repository;

import com.dumva.problem.core.problem.domain.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByTagName(String tagName);

    @Query("SELECT t.tagName FROM Tag t ORDER BY t.tagName ASC")
    List<String> findAllTagNames();
}
