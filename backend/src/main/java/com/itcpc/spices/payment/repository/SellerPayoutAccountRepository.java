package com.itcpc.spices.payment.repository;
import com.itcpc.spices.payment.entity.SellerPayoutAccount; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface SellerPayoutAccountRepository extends JpaRepository<SellerPayoutAccount,Long>{ Optional<SellerPayoutAccount> findBySellerId(Long id); Optional<SellerPayoutAccount> findByFundAccountId(String id); }
