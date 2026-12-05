
package com.itcpc.spices.auction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.itcpc.spices.auction.entity.AuctionStatus;

import lombok.Data;

@Data
public class AuctionResponse {

    private Long auctionId;

    private Long lotId;

    private Long auctioneerId;

    private BigDecimal startingPrice;

    private BigDecimal currentHighestBid;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private AuctionStatus status;
}
