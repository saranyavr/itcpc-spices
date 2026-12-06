package com.itcpc.spices.pricing.service;

import com.itcpc.spices.common.exception.ResourceNotFoundException;
import com.itcpc.spices.pricing.PriceChangedEvent;
import com.itcpc.spices.pricing.dto.ClosePriceRequest;
import com.itcpc.spices.pricing.dto.CreatePriceRequest;
import com.itcpc.spices.pricing.dto.PriceResponse;
import com.itcpc.spices.pricing.entity.PriceEntry;
import com.itcpc.spices.pricing.repository.PriceEntryRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PriceService {

    private final PriceEntryRepository repository;
    private final ApplicationEventPublisher events;

    public PriceService(PriceEntryRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    @Transactional
    public PriceResponse create(CreatePriceRequest request) {
        if (repository.existsByPriceDate(request.priceDate())) {
            throw new IllegalArgumentException("Price for " + request.priceDate() + " already exists");
        }
        PriceEntry entry = new PriceEntry();
        entry.setPriceDate(request.priceDate());
        entry.setOpenPrice(request.openPrice());
        PriceEntry saved = repository.save(entry);
        publish(saved);
        return toResponse(saved);
    }

    @Transactional
    public PriceResponse setClosePrice(LocalDate date, ClosePriceRequest request) {
        PriceEntry entry = repository.findByPriceDate(date)
                .orElseThrow(() -> new ResourceNotFoundException("No price found for " + date));
        entry.setClosePrice(request.closePrice());
        publish(entry);
        return toResponse(entry);
    }

    @Transactional(readOnly = true)
    public List<PriceResponse> getRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("'from' must not be after 'to'");
        }
        return repository.findByPriceDateBetweenOrderByPriceDateAsc(from, to).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PriceResponse getLatest() {
        return repository.findFirstByOrderByPriceDateDesc()
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No prices yet"));
    }

    private void publish(PriceEntry e) {
        events.publishEvent(new PriceChangedEvent(e.getPriceDate(), e.getOpenPrice(), e.getClosePrice()));
    }

    private PriceResponse toResponse(PriceEntry e) {
        return new PriceResponse(e.getId(), e.getPriceDate(), e.getOpenPrice(), e.getClosePrice());
    }
}