package com.sseumsseum.api.feed.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sseumsseum.api.feed.entity.Comment;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Object[]> countByLedgerIdxIn(@Param("ledgerIdxList") List<Long> ledgerIdxList);

    List<Comment> findAllByLedgerId(@Param("ledgerIdx") Long ledgerIdx);

    List<Comment> findTopLevel(@Param("ledgerIdx") Long ledgerIdx, @Param("cursor") Long cursor, Pageable pageable);

    List<Comment> findByParentIds(@Param("parentIdxList") List<Long> parentIdxList);
}
