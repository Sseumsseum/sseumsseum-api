package com.sseumsseum.api.paymentmethod.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sseumsseum.api.paymentmethod.entity.PaymentMethod;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    List<PaymentMethod> findByMemberIsNullOrMember_Idx(@Param("memberIdx") Long memberIdx);
}
