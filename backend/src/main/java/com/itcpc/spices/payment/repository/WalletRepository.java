package com.itcpc.spices.payment.repository;
import com.itcpc.spices.payment.entity.SellerWallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
public interface WalletRepository extends JpaRepository<SellerWallet,Long> {
 Optional<SellerWallet> findBySellerId(Long sellerId);
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select w from SellerWallet w where w.sellerId = :sellerId")
 Optional<SellerWallet> findBySellerIdForUpdate(@Param("sellerId") Long sellerId);
}
