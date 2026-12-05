
package com.itcpc.spices.auction.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.itcpc.spices.auction.dto.AuctionRequest;
import com.itcpc.spices.auction.dto.AuctionResponse;
import com.itcpc.spices.auction.entity.Auction;
import com.itcpc.spices.auction.entity.AuctionStatus;
import com.itcpc.spices.auction.repository.AuctionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuctionServiceImpl implements AuctionService {

    private final AuctionRepository auctionRepository;

    @Override
    public AuctionResponse createAuction(AuctionRequest request) {

        if (request.getStartingPrice() == null ||
                request.getStartingPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Starting price must be greater than zero");
        }

        if (request.getStartTime() == null ||
                request.getEndTime() == null ||
                !request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("Invalid auction time");
        }

        Auction auction = Auction.builder()
                .lotId(request.getLotId())
                .auctioneerId(request.getAuctioneerId())
                .startingPrice(request.getStartingPrice())
                .currentHighestBid(request.getStartingPrice())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(AuctionStatus.SCHEDULED)
                .build();

        Auction savedAuction = auctionRepository.save(auction);

        return mapToResponse(savedAuction);
    }

    @Override
    public AuctionResponse getAuctionById(Long auctionId) {

        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new RuntimeException("Auction not found"));

        return mapToResponse(auction);
    }

    @Override
    public List<AuctionResponse> getAllAuctions() {

        return auctionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public void cancelAuction(Long auctionId) {

        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new RuntimeException("Auction not found"));

        if (auction.getStatus() != AuctionStatus.SCHEDULED) {
            throw new IllegalStateException(
                    "Only scheduled auctions can be cancelled");
        }

        auction.setStatus(AuctionStatus.CANCELLED);

        auctionRepository.save(auction);
    }

    private AuctionResponse mapToResponse(Auction auction) {

        AuctionResponse response = new AuctionResponse();

        response.setAuctionId(auction.getAuctionId());
        response.setLotId(auction.getLotId());
        response.setAuctioneerId(auction.getAuctioneerId());
        response.setStartingPrice(auction.getStartingPrice());
        response.setCurrentHighestBid(auction.getCurrentHighestBid());
        response.setStartTime(auction.getStartTime());
        response.setEndTime(auction.getEndTime());
        response.setStatus(auction.getStatus());

        return response;
    }
}
