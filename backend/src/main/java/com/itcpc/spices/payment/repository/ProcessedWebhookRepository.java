package com.itcpc.spices.payment.repository;
import com.itcpc.spices.payment.entity.ProcessedWebhook; import org.springframework.data.jpa.repository.JpaRepository;
public interface ProcessedWebhookRepository extends JpaRepository<ProcessedWebhook,String>{}
