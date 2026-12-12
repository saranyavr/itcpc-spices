package com.itcpc.spices.payment.entity;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="payment_processed_webhook") public class ProcessedWebhook {
 @Id @Column(name="event_id",length=120) private String eventId;
 @Column(name="processed_at",nullable=false) private LocalDateTime processedAt=LocalDateTime.now();
 protected ProcessedWebhook(){} public ProcessedWebhook(String id){this.eventId=id;}
}
