package com.sseumsseum.api.ledger.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sseumsseum.api.ledger.entity.Ledger;

@Repository
public interface LedgerRepository extends JpaRepository<Ledger, Long> {

    List<Ledger> findFeed(@Param("cursorDate") LocalDateTime cursorDate, @Param("cursorIdx") Long cursorIdx, @Param("memberIdx") Long memberIdx, Pageable pageable);

    Optional<Ledger> findFeedDetail(@Param("idx") Long idx);

    boolean existsByIdxAndIsDeletedFalse(Long idx);
}