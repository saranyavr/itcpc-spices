package com.itcpc.spices.payment;

/**
 * Implemented by the billing module. Payment never reads bills directly,
 * so the amount always comes from the server side.
 */
public interface BillLookup {

    /** @throws com.itcpc.spices.common.exception.ResourceNotFoundException if the bill does not exist */
    PayableBill getPayableBill(Long billId);
}
