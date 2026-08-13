package com.sseumsseum.api.feed.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sseumsseum.api.feed.entity.FeedHide;

@Repository
public interface FeedHideRepository extends JpaRepository<FeedHide, Long> {

    boolean existsHidden(@Param("ledgerIdx") Long ledgerIdx, @Param("memberIdx") Long memberIdx);

    @Modifying
    void deleteHidden(@Param("ledgerIdx") Long ledgerIdx, @Param("memberIdx") Long memberIdx);
}
