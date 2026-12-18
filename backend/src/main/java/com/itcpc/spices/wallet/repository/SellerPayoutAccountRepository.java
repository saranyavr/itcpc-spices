package com.itcpc.spices.wallet.repository;

import com.itcpc.spices.wallet.entity.SellerPayoutAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SellerPayoutAccountRepository extends JpaRepository<SellerPayoutAccount, Long> {

    Optional<SellerPayoutAccount> findBySellerId(Long sellerId);
}
