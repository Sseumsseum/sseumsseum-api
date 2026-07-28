package com.sseumsseum.api.feed.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sseumsseum.api.feed.entity.Heart;

@Repository
public interface HeartRepository extends JpaRepository<Heart, Long> {

    List<Object[]> countByLedgerIdxIn(@Param("ledgerIdxList") List<Long> ledgerIdxList);

    List<Long> findHeartedLedgerIds(@Param("memberIdx") Long memberIdx, @Param("ledgerIdxList") List<Long> ledgerIdxList);

    long countByLedger(@Param("ledgerIdx") Long ledgerIdx);

    boolean existsHearted(@Param("ledgerIdx") Long ledgerIdx, @Param("memberIdx") Long memberIdx);
}
