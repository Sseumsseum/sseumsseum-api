package com.sseumsseum.api.ledger.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sseumsseum.api.ledger.entity.LedgerImage;

@Repository
public interface LedgerImageRepository extends JpaRepository<LedgerImage, Long> {

    List<LedgerImage> findByLedgerImages(@Param("ledgerIdxList") List<Long> ledgerIdxList);

    List<LedgerImage> findByLedgerImage(@Param("ledgerIdx") Long ledgerIdx);
}
