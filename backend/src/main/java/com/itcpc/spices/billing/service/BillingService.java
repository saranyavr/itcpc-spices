package com.itcpc.spices.billing.service;

import com.itcpc.spices.billing.dto.BillResponse;
import com.itcpc.spices.billing.dto.CreateBillRequest;
import com.itcpc.spices.billing.entity.Bill;
import com.itcpc.spices.billing.entity.BillStatus;
import com.itcpc.spices.billing.repository.BillRepository;
import com.itcpc.spices.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BillingService {

    private final BillRepository billRepository;

    public BillingService(BillRepository billRepository) {
        this.billRepository = billRepository;
    }

    public BillResponse create(CreateBillRequest request) {
        if (billRepository.existsByLotId(request.lotId())) {
            throw new IllegalArgumentException("A bill already exists for lot " + request.lotId());
        }

        Bill bill = new Bill();
        bill.setLotId(request.lotId());
        bill.setTraderId(request.traderId());
        bill.setSellerId(request.sellerId());
        bill.setTotalAmount(request.totalAmount());
        bill.setStatus(BillStatus.UNPAID);
        return BillResponse.from(billRepository.save(bill));
    }

    @Transactional(readOnly = true)
    public BillResponse getById(Long id) {
        return BillResponse.from(findBill(id));
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getAll(Long traderId) {
        List<Bill> bills = traderId == null
                ? billRepository.findAllByOrderByCreatedAtDesc()
                : billRepository.findAllByTraderIdOrderByCreatedAtDesc(traderId);
        return bills.stream().map(BillResponse::from).toList();
    }

    public BillResponse updateStatus(Long id, BillStatus status) {
        Bill bill = findBill(id);
        bill.setStatus(status);
        return BillResponse.from(billRepository.save(bill));
    }

    private Bill findBill(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + id));
    }
}
