package com.itcpc.spices.wallet.repository;

import com.itcpc.spices.wallet.entity.Wallet;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findBySellerId(Long sellerId);

    /** Row lock: two payments for the same seller can never overwrite each other's balance. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Wallet w where w.sellerId = :sellerId")
    Optional<Wallet> findBySellerIdForUpdate(@Param("sellerId") Long sellerId);

    /** Race-safe "create wallet on first use". */
    @Modifying
    @Query(value = "INSERT INTO wallet (seller_id, balance_paise, created_at, updated_at) "
            + "VALUES (:sellerId, 0, now(), now()) ON CONFLICT (seller_id) DO NOTHING", nativeQuery = true)
    int createIfMissing(@Param("sellerId") Long sellerId);
}
