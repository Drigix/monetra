package com.monetra.monetra.investment.infrastructure.config;

import com.monetra.monetra.investment.domain.model.ForeignPriceAdjustment;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(InvestmentValuationProperties.class)
public class InvestmentValuationConfig {

    @Bean
    ForeignPriceAdjustment foreignPriceAdjustment(InvestmentValuationProperties properties) {
        return new ForeignPriceAdjustment(properties.foreignPriceAdjustmentPercent());
    }
}
