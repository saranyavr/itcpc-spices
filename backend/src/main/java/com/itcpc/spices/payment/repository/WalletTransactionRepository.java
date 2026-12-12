package com.itcpc.spices.payment.repository;
import com.itcpc.spices.payment.entity.WalletTransaction; import org.springframework.data.jpa.repository.JpaRepository;
public interface WalletTransactionRepository extends JpaRepository<WalletTransaction,Long>{ boolean existsBySourceReference(String sourceReference); }
