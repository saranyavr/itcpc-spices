package com.itcpc.spices.payment.repository;
import com.itcpc.spices.payment.entity.SellerWithdrawal; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.Optional;
public interface WithdrawalRepository extends JpaRepository<SellerWithdrawal,Long>{ List<SellerWithdrawal> findAllBySellerIdOrderByCreatedAtDesc(Long id); Optional<SellerWithdrawal> findByReferenceId(String ref); }
