package com.itcpc.spices.wallet.service;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Turns on @Scheduled so stuck withdrawals are retried automatically. */
@Configuration
@EnableScheduling
public class WalletSchedulingConfig {
}
