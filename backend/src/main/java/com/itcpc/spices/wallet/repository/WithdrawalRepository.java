package com.itcpc.spices.wallet.repository;

import com.itcpc.spices.wallet.entity.Withdrawal;
import com.itcpc.spices.wallet.entity.WithdrawalStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WithdrawalRepository extends JpaRepository<Withdrawal, Long> {

    List<Withdrawal> findBySellerIdOrderByIdDesc(Long sellerId, Pageable pageable);

    List<Withdrawal> findAllByOrderByIdDesc(Pageable pageable);

    Optional<Withdrawal> findByGatewayPayoutId(String gatewayPayoutId);

    boolean existsBySellerIdAndStatus(Long sellerId, WithdrawalStatus status);

    List<Withdrawal> findByStatusAndUpdatedAtBefore(WithdrawalStatus status, LocalDateTime before);

    /** Row lock: a webhook and a retry can never both settle the same withdrawal. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Withdrawal w where w.id = :id")
    Optional<Withdrawal> findByIdForUpdate(@Param("id") Long id);
}
