package com.musicstreaming.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RecommendationStrategyFactory {

    @Autowired
    private BasicRecommendationStrategy basicStrategy;

    public RecommendationStrategy getStrategy(String type) {
        // Factory Pattern implementation to dispense different recommendation strategies
        if ("BASIC".equalsIgnoreCase(type)) {
            return basicStrategy;
        }
        
        // By default, or "BASIC", return the BasicRecommendationStrategy
        return basicStrategy;
    }
}
