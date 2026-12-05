package com.itcpc.spices.billing.repository;

import com.itcpc.spices.billing.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillRepository extends JpaRepository<Bill, Long> {
    boolean existsByLotId(Long lotId);

    List<Bill> findAllByOrderByCreatedAtDesc();

    List<Bill> findAllByTraderIdOrderByCreatedAtDesc(Long traderId);
}
