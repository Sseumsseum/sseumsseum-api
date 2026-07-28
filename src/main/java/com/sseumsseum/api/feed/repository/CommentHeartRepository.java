package com.sseumsseum.api.feed.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sseumsseum.api.feed.entity.CommentHeart;

@Repository
public interface CommentHeartRepository extends JpaRepository<CommentHeart, Long> {

    List<Object[]> countByCommentIdxIn(@Param("commentIdxList") List<Long> commentIdxList);

    List<Long> findHeartedCommentIds(@Param("memberIdx") Long memberIdx, @Param("commentIdxList") List<Long> commentIdxList);

    @Modifying
    void deleteByCommentIds(@Param("commentIdxList") List<Long> commentIdxList);
}
