package com.itcpc.spices.wallet.repository;

import com.itcpc.spices.wallet.entity.WalletTransaction;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {

    boolean existsByReferenceKey(String referenceKey);

    List<WalletTransaction> findByWalletIdOrderByIdDesc(Long walletId, Pageable pageable);
}
