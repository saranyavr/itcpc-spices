package com.itcpc.spices.pricing.service;

import com.itcpc.spices.common.exception.ResourceNotFoundException;
import com.itcpc.spices.pricing.dto.ClosePriceRequest;
import com.itcpc.spices.pricing.dto.CreatePriceRequest;
import com.itcpc.spices.pricing.dto.PriceResponse;
import com.itcpc.spices.pricing.entity.PriceEntry;
import com.itcpc.spices.pricing.repository.PriceEntryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PriceServiceTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 5);

    @Mock
    PriceEntryRepository repository;

    @InjectMocks
    PriceService priceService;

    @Mock
    ApplicationEventPublisher events;

    @Test
    void createSavesOpenPrice() {
        when(repository.existsByPriceDate(DAY)).thenReturn(false);
        when(repository.save(any(PriceEntry.class))).thenAnswer(inv -> inv.getArgument(0));

        PriceResponse result = priceService.create(new CreatePriceRequest(DAY, new BigDecimal("2500")));

        assertThat(result.priceDate()).isEqualTo(DAY);
        assertThat(result.openPrice()).isEqualByComparingTo("2500");
        assertThat(result.closePrice()).isNull();
    }

    @Test
    void createRejectsSecondPriceForSameDate() {
        when(repository.existsByPriceDate(DAY)).thenReturn(true);

        assertThatThrownBy(() -> priceService.create(new CreatePriceRequest(DAY, new BigDecimal("2500"))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void setClosePriceUpdatesExistingEntry() {
        PriceEntry entry = new PriceEntry();
        entry.setPriceDate(DAY);
        entry.setOpenPrice(new BigDecimal("2500"));
        when(repository.findByPriceDate(DAY)).thenReturn(Optional.of(entry));

        PriceResponse result = priceService.setClosePrice(DAY, new ClosePriceRequest(new BigDecimal("2650")));

        assertThat(result.closePrice()).isEqualByComparingTo("2650");
        assertThat(result.openPrice()).isEqualByComparingTo("2500");
    }

    @Test
    void setClosePriceFailsWhenNoOpenPriceForDate() {
        when(repository.findByPriceDate(DAY)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> priceService.setClosePrice(DAY, new ClosePriceRequest(new BigDecimal("2650"))))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void rangeRejectsFromAfterTo() {
        assertThatThrownBy(() -> priceService.getRange(DAY.plusDays(1), DAY))
                .isInstanceOf(IllegalArgumentException.class);
    }
}