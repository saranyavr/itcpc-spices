
package com.itcpc.spices.auction.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.itcpc.spices.auction.dto.AuctionRequest;
import com.itcpc.spices.auction.dto.AuctionResponse;
import com.itcpc.spices.auction.service.AuctionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auctions")
@RequiredArgsConstructor
public class AuctionController {

    private final AuctionService auctionService;

    // Create Auction
    @PostMapping
    public ResponseEntity<AuctionResponse> createAuction(
            @RequestBody AuctionRequest request) {

        AuctionResponse response = auctionService.createAuction(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get Auction By ID
    @GetMapping("/{auctionId}")
    public ResponseEntity<AuctionResponse> getAuctionById(
            @PathVariable Long auctionId) {

        return ResponseEntity.ok(
                auctionService.getAuctionById(auctionId));
    }

    // Get All Auctions
    @GetMapping
    public ResponseEntity<List<AuctionResponse>> getAllAuctions() {

        return ResponseEntity.ok(
                auctionService.getAllAuctions());
    }

    // Cancel Auction
    @PutMapping("/{auctionId}/cancel")
    public ResponseEntity<String> cancelAuction(
            @PathVariable Long auctionId) {

        auctionService.cancelAuction(auctionId);

        return ResponseEntity.ok("Auction cancelled successfully");
    }
}
