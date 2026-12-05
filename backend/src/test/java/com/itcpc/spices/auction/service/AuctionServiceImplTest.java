package com.itcpc.spices.auction.service;

import com.itcpc.spices.auction.dto.AuctionRequest;
import com.itcpc.spices.auction.dto.AuctionResponse;
import com.itcpc.spices.auction.entity.Auction;
import com.itcpc.spices.auction.entity.AuctionStatus;
import com.itcpc.spices.auction.repository.AuctionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuctionServiceImplTest {

    @Mock
    private AuctionRepository auctionRepository;

    @InjectMocks
    private AuctionServiceImpl auctionService;

    @Test
    void createAuctionSavesScheduledAuctionAndReturnsResponse() {
        AuctionRequest request = createRequest();
        when(auctionRepository.save(any(Auction.class)))
                .thenAnswer(invocation -> {
                    Auction auction = invocation.getArgument(0);
                    auction.setAuctionId(1L);
                    return auction;
                });

        AuctionResponse response = auctionService.createAuction(request);

        assertEquals(1L, response.getAuctionId());
        assertEquals(2L, response.getLotId());
        assertEquals(3L, response.getAuctioneerId());
        assertEquals(new BigDecimal("125.50"), response.getStartingPrice());
        assertEquals(new BigDecimal("125.50"), response.getCurrentHighestBid());
        assertEquals(request.getStartTime(), response.getStartTime());
        assertEquals(request.getEndTime(), response.getEndTime());
        assertEquals(AuctionStatus.SCHEDULED, response.getStatus());
        verify(auctionRepository).save(any(Auction.class));
    }

    @Test
    void createAuctionRejectsNullOrNonPositiveStartingPrice() {
        AuctionRequest request = createRequest();
        request.setStartingPrice(BigDecimal.ZERO);

        assertThrows(IllegalArgumentException.class, () -> auctionService.createAuction(request));

        request.setStartingPrice(null);
        assertThrows(IllegalArgumentException.class, () -> auctionService.createAuction(request));
        verify(auctionRepository, never()).save(any(Auction.class));
    }

    @Test
    void createAuctionRejectsMissingOrInvalidTimes() {
        AuctionRequest request = createRequest();
        request.setEndTime(request.getStartTime());

        assertThrows(IllegalArgumentException.class, () -> auctionService.createAuction(request));

        request.setEndTime(null);
        assertThrows(IllegalArgumentException.class, () -> auctionService.createAuction(request));

        request.setEndTime(LocalDateTime.now().plusHours(2));
        request.setStartTime(null);
        assertThrows(IllegalArgumentException.class, () -> auctionService.createAuction(request));
        verify(auctionRepository, never()).save(any(Auction.class));
    }

    @Test
    void getAuctionByIdReturnsMappedAuction() {
        Auction auction = createAuction();
        when(auctionRepository.findById(1L)).thenReturn(Optional.of(auction));

        AuctionResponse response = auctionService.getAuctionById(1L);

        assertEquals(1L, response.getAuctionId());
        assertEquals(2L, response.getLotId());
        assertEquals(AuctionStatus.SCHEDULED, response.getStatus());
    }

    @Test
    void getAuctionByIdThrowsWhenAuctionDoesNotExist() {
        when(auctionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> auctionService.getAuctionById(1L));
    }

    @Test
    void getAllAuctionsReturnsMappedAuctions() {
        when(auctionRepository.findAll()).thenReturn(List.of(createAuction()));

        List<AuctionResponse> responses = auctionService.getAllAuctions();

        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).getAuctionId());
        assertEquals(2L, responses.get(0).getLotId());
    }

    @Test
    void cancelAuctionUpdatesScheduledAuction() {
        Auction auction = createAuction();
        when(auctionRepository.findById(1L)).thenReturn(Optional.of(auction));
        when(auctionRepository.save(auction)).thenReturn(auction);

        auctionService.cancelAuction(1L);

        assertEquals(AuctionStatus.CANCELLED, auction.getStatus());
        verify(auctionRepository).save(auction);
    }

    @Test
    void cancelAuctionRejectsNonScheduledAuction() {
        Auction auction = createAuction();
        auction.setStatus(AuctionStatus.LIVE);
        when(auctionRepository.findById(1L)).thenReturn(Optional.of(auction));

        assertThrows(IllegalStateException.class, () -> auctionService.cancelAuction(1L));
        verify(auctionRepository, never()).save(any(Auction.class));
    }

    @Test
    void cancelAuctionThrowsWhenAuctionDoesNotExist() {
        when(auctionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> auctionService.cancelAuction(1L));
        verify(auctionRepository, never()).save(any(Auction.class));
    }

    private AuctionRequest createRequest() {
        AuctionRequest request = new AuctionRequest();
        request.setLotId(2L);
        request.setAuctioneerId(3L);
        request.setStartingPrice(new BigDecimal("125.50"));
        request.setStartTime(LocalDateTime.of(2026, 12, 5, 10, 0));
        request.setEndTime(LocalDateTime.of(2026, 12, 5, 11, 0));
        return request;
    }

    private Auction createAuction() {
        return Auction.builder()
                .auctionId(1L)
                .lotId(2L)
                .auctioneerId(3L)
                .startingPrice(new BigDecimal("125.50"))
                .currentHighestBid(new BigDecimal("125.50"))
                .startTime(LocalDateTime.of(2026, 12, 5, 10, 0))
                .endTime(LocalDateTime.of(2026, 12, 5, 11, 0))
                .status(AuctionStatus.SCHEDULED)
                .build();
    }
}
