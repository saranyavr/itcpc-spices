package com.itcpc.spices.payment.service;

import com.itcpc.spices.payment.PaymentApi;
import com.itcpc.spices.payment.entity.PaymentStatus;
import com.itcpc.spices.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;

@Service
public class PaymentApiImpl implements PaymentApi {

    private final PaymentRepository paymentRepository;

    public PaymentApiImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public boolean isBillPaid(Long billId) {
        return paymentRepository.existsByBillIdAndStatus(billId, PaymentStatus.PAID);
    }
}