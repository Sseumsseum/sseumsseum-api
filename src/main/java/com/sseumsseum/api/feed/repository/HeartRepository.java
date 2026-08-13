package com.sseumsseum.api.feed.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sseumsseum.api.common.TargetType;
import com.sseumsseum.api.feed.entity.Heart;

@Repository
public interface HeartRepository extends JpaRepository<Heart, Long> {

    List<Object[]> countByTargetIdxIn(@Param("tableType") TargetType tableType, @Param("targetIdxList") List<Long> targetIdxList);

    List<Long> findHeartedTargetIds(@Param("tableType") TargetType tableType, @Param("memberIdx") Long memberIdx, @Param("targetIdxList") List<Long> targetIdxList);

    long countByTarget(@Param("tableType") TargetType tableType, @Param("targetIdx") Long targetIdx);

    boolean existsHearted(@Param("tableType") TargetType tableType, @Param("targetIdx") Long targetIdx, @Param("memberIdx") Long memberIdx);

    @Modifying
    void deleteHearted(@Param("tableType") TargetType tableType, @Param("targetIdx") Long targetIdx, @Param("memberIdx") Long memberIdx);

    @Modifying
    void deleteByTargetIds(@Param("tableType") TargetType tableType, @Param("targetIdxList") List<Long> targetIdxList);
}
