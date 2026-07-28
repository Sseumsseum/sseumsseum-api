package com.sseumsseum.api.category.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sseumsseum.api.category.entity.Category;
import com.sseumsseum.api.ledger.entity.LedgerType;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByGroupType(@Param("groupType") LedgerType groupType, @Param("memberIdx") Long memberIdx);
}
