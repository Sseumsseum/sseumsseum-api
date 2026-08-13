package com.sseumsseum.api.feed.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sseumsseum.api.common.BusinessException;
import com.sseumsseum.api.common.ErrorCode;
import com.sseumsseum.api.common.TargetType;
import com.sseumsseum.api.feed.dto.CommentCreateRequest;
import com.sseumsseum.api.feed.dto.CommentCreateResponse;
import com.sseumsseum.api.feed.dto.CommentResponse;
import com.sseumsseum.api.feed.dto.FeedDetailResponse;
import com.sseumsseum.api.feed.dto.FeedResponse;
import com.sseumsseum.api.feed.dto.HeartResponse;
import com.sseumsseum.api.feed.entity.Comment;
import com.sseumsseum.api.feed.entity.FeedHide;
import com.sseumsseum.api.feed.entity.Heart;
import com.sseumsseum.api.feed.repository.CommentRepository;
import com.sseumsseum.api.feed.repository.FeedHideRepository;
import com.sseumsseum.api.feed.repository.HeartRepository;
import com.sseumsseum.api.ledger.entity.Ledger;
import com.sseumsseum.api.ledger.entity.LedgerImage;
import com.sseumsseum.api.ledger.repository.LedgerImageRepository;
import com.sseumsseum.api.ledger.repository.LedgerRepository;
import com.sseumsseum.api.member.entity.Member;
import com.sseumsseum.api.member.repository.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FeedService {

    private final LedgerRepository ledgerRepository;
    private final LedgerImageRepository ledgerImageRepository;
    private final HeartRepository heartRepository;
    private final CommentRepository commentRepository;
    private final FeedHideRepository feedHideRepository;
    private final MemberRepository memberRepository;

    public List<FeedResponse> getFeeds(Long cursor, int size) {
        Long currentMemberIdx = getCurrentMemberIdx();

        LocalDateTime cursorDate = null;
        if (cursor != null)
            cursorDate = ledgerRepository.findById(cursor).map(Ledger::getDate).orElse(null);

        Pageable pageable = PageRequest.of(0, size);
        List<Ledger> ledgers = ledgerRepository.findFeed(cursorDate, cursor, currentMemberIdx, pageable);

        if (ledgers.isEmpty())
            return List.of();

        List<Long> ledgerIdxList = ledgers.stream().map(Ledger::getIdx).collect(Collectors.toList());
        Map<Long, Long> heartCountMap = toCountMap(heartRepository.countByTargetIdxIn(TargetType.LEDGER, ledgerIdxList));
        Map<Long, Long> commentCountMap = toCountMap(commentRepository.countByLedgerIdxIn(ledgerIdxList));

        Set<Long> heartedLedgerIdxSet = new HashSet<>(heartRepository.findHeartedTargetIds(TargetType.LEDGER, currentMemberIdx, ledgerIdxList));

        Map<Long, List<String>> imageMap = ledgerImageRepository.findByLedgerImages(ledgerIdxList)
                .stream().collect(Collectors.groupingBy(image -> image.getLedger().getIdx(), Collectors.mapping(LedgerImage::getImagePath, Collectors.toList())));

        return ledgers.stream()
                .map(ledger -> FeedResponse.of(
                        ledger,
                        heartCountMap.getOrDefault(ledger.getIdx(), 0L),
                        heartedLedgerIdxSet.contains(ledger.getIdx()),
                        commentCountMap.getOrDefault(ledger.getIdx(), 0L),
                        imageMap.getOrDefault(ledger.getIdx(), List.of())))
                .collect(Collectors.toList());
    }

    public FeedDetailResponse getFeedDetail(Long ledgerIdx) {
        Ledger ledger = ledgerRepository.findFeedDetail(ledgerIdx).orElseThrow(() -> new BusinessException(ErrorCode.FEED_NOT_FOUND));

        Long currentMemberIdx = getCurrentMemberIdx();

        List<String> images = ledgerImageRepository.findByLedgerImage(ledgerIdx).stream().map(LedgerImage::getImagePath).collect(Collectors.toList());

        long heartCount = heartRepository.countByTarget(TargetType.LEDGER, ledgerIdx);
        boolean isHearted = heartRepository.existsHearted(TargetType.LEDGER, ledgerIdx, currentMemberIdx);

        List<Comment> allComments = commentRepository.findAllByLedgerId(ledgerIdx);
        List<CommentResponse> comments = buildCommentTree(allComments, currentMemberIdx);

        return FeedDetailResponse.of(ledger, images, heartCount, isHearted, allComments.size(), comments);
    }

    public List<CommentResponse> getComments(Long ledgerIdx, Long cursor, int size) {
        if (!ledgerRepository.existsByIdxAndIsDeletedFalse(ledgerIdx))
            throw new BusinessException(ErrorCode.LEDGER_NOT_FOUND);

        Pageable pageable = PageRequest.of(0, size);
        List<Comment> topLevelComments = commentRepository.findTopLevel(ledgerIdx, cursor, pageable);

        if (topLevelComments.isEmpty())
            return List.of();

        List<Long> topLevelIdxList = topLevelComments.stream().map(Comment::getIdx).collect(Collectors.toList());
        List<Comment> descendants = fetchDescendants(topLevelIdxList);

        List<Comment> allComments = new ArrayList<>(topLevelComments);
        allComments.addAll(descendants);

        return buildCommentTree(allComments, getCurrentMemberIdx());
    }

    @Transactional
    public CommentCreateResponse createComment(Long ledgerIdx, CommentCreateRequest request) {
        Ledger ledger = ledgerRepository.findById(ledgerIdx)
                .filter(l -> !Boolean.TRUE.equals(l.getIsDeleted()))
                .orElseThrow(() -> new BusinessException(ErrorCode.LEDGER_NOT_FOUND));

        Comment parentComment = null;
        if (request.getParentCommentIdx() != null) {
            parentComment = commentRepository.findById(request.getParentCommentIdx())
                    .filter(c -> c.getLedger().getIdx().equals(ledgerIdx))
                    .orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));
        }

        Comment comment = Comment.builder()
                .ledger(ledger)
                .member(getCurrentMember())
                .parentComment(parentComment)
                .content(request.getContent())
                .build();

        commentRepository.save(comment);

        return CommentCreateResponse.of(comment);
    }

    @Transactional
    public void hideFeed(Long ledgerIdx) {
        Ledger ledger = ledgerRepository.findFeedDetail(ledgerIdx).orElseThrow(() -> new BusinessException(ErrorCode.FEED_NOT_FOUND));

        Member member = getCurrentMember();

        if (feedHideRepository.existsHidden(ledgerIdx, member.getIdx())) return;

        feedHideRepository.save(FeedHide.builder().ledger(ledger).member(member).build());
    }

    @Transactional
    public void unhideFeed(Long ledgerIdx) {
        feedHideRepository.deleteHidden(ledgerIdx, getCurrentMemberIdx());
    }

    @Transactional
    public HeartResponse likeFeed(Long ledgerIdx) {
        ledgerRepository.findFeedDetail(ledgerIdx).orElseThrow(() -> new BusinessException(ErrorCode.FEED_NOT_FOUND));

        Member member = getCurrentMember();
        
        if (!heartRepository.existsHearted(TargetType.LEDGER, ledgerIdx, member.getIdx()))
            heartRepository.save(Heart.builder().tableType(TargetType.LEDGER).targetIdx(ledgerIdx).member(member).build());

        return HeartResponse.of(ledgerIdx, heartRepository.countByTarget(TargetType.LEDGER, ledgerIdx), true);
    }

    @Transactional
    public HeartResponse unlikeFeed(Long ledgerIdx) {
        if (!ledgerRepository.existsByIdxAndIsDeletedFalse(ledgerIdx))
            throw new BusinessException(ErrorCode.FEED_NOT_FOUND);

        heartRepository.deleteHearted(TargetType.LEDGER, ledgerIdx, getCurrentMemberIdx());

        return HeartResponse.of(ledgerIdx, heartRepository.countByTarget(TargetType.LEDGER, ledgerIdx), false);
    }

    @Transactional
    public void deleteComment(Long commentIdx) {
        Comment comment = commentRepository.findById(commentIdx)
                .orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));

        if (!comment.getMember().getIdx().equals(getCurrentMemberIdx()))
            throw new BusinessException(ErrorCode.COMMENT_ACCESS_DENIED);

        List<Comment> descendants = fetchDescendants(List.of(commentIdx));

        List<Long> targetIdxList = new ArrayList<>(descendants.stream().map(Comment::getIdx).toList());
        targetIdxList.add(commentIdx);

        heartRepository.deleteByTargetIds(TargetType.COMMENT, targetIdxList);

        // 자식이 부모보다 먼저 삭제되어야 parent_idx FK 제약을 위반하지 않음
        Collections.reverse(descendants);
        commentRepository.deleteAll(descendants);
        commentRepository.delete(comment);
    }

    private List<Comment> fetchDescendants(List<Long> parentIdxList) {
        List<Comment> descendants = new ArrayList<>();
        List<Long> currentLevelIdxList = parentIdxList;

        while (!currentLevelIdxList.isEmpty()) {
            List<Comment> children = commentRepository.findByParentIds(currentLevelIdxList);
            if (children.isEmpty())
                break;

            descendants.addAll(children);
            currentLevelIdxList = children.stream().map(Comment::getIdx).collect(Collectors.toList());
        }

        return descendants;
    }

    private List<CommentResponse> buildCommentTree(List<Comment> allComments, Long currentMemberIdx) {
        if (allComments.isEmpty())
            return List.of();

        List<Long> commentIdxList = allComments.stream().map(Comment::getIdx).collect(Collectors.toList());
        Map<Long, Long> commentHeartCountMap = toCountMap(heartRepository.countByTargetIdxIn(TargetType.COMMENT, commentIdxList));
        Set<Long> heartedCommentIdxSet = new HashSet<>(heartRepository.findHeartedTargetIds(TargetType.COMMENT, currentMemberIdx, commentIdxList));

        Map<Long, List<Comment>> childrenByParentIdx = allComments.stream()
                .filter(comment -> comment.getParentComment() != null)
                .collect(Collectors.groupingBy(comment -> comment.getParentComment().getIdx()));

        return allComments.stream()
                .filter(comment -> comment.getParentComment() == null)
                .map(comment -> toCommentResponse(comment, childrenByParentIdx, commentHeartCountMap, heartedCommentIdxSet, currentMemberIdx))
                .collect(Collectors.toList());
    }

    private CommentResponse toCommentResponse(Comment comment, Map<Long, List<Comment>> childrenByParentIdx,
            Map<Long, Long> heartCountMap, Set<Long> heartedIdxSet, Long currentMemberIdx) {
        List<CommentResponse> replies = childrenByParentIdx.getOrDefault(comment.getIdx(), List.of())
                .stream()
                .map(child -> toCommentResponse(child, childrenByParentIdx, heartCountMap, heartedIdxSet, currentMemberIdx))
                .collect(Collectors.toList());

        return CommentResponse.of(comment,
                heartCountMap.getOrDefault(comment.getIdx(), 0L),
                heartedIdxSet.contains(comment.getIdx()),
                comment.getMember().getIdx().equals(currentMemberIdx),
                replies);
    }

    private Map<Long, Long> toCountMap(List<Object[]> rows) {
        Map<Long, Long> map = new HashMap<>();

        for (Object[] row : rows)
            map.put((Long) row[0], (Long) row[1]);

        return map;
    }

    private Long getCurrentMemberIdx() {
        return getCurrentMember().getIdx();
    }

    private Member getCurrentMember() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return memberRepository.findByEmail(email).orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
    }
}
