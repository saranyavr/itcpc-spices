
package com.itcpc.spices.auction.service;

import java.util.List;

import com.itcpc.spices.auction.dto.AuctionRequest;
import com.itcpc.spices.auction.dto.AuctionResponse;

public interface AuctionService {

    AuctionResponse createAuction(AuctionRequest request);

    AuctionResponse getAuctionById(Long auctionId);

    List<AuctionResponse> getAllAuctions();

    void cancelAuction(Long auctionId);
}
