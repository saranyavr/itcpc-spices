
package com.itcpc.spices.auction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AuctionRequest {

    private Long lotId;

    private Long auctioneerId;

    private BigDecimal startingPrice;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}
