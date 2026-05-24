package com.banking.strategy;

import org.springframework.stereotype.Component;

@Component("noInterest")
class NoInterestStrategy implements InterestStrategy {
    @Override public double calculateInterest(double balance) { return 0; }
    @Override public String getDescription() { return "No interest"; }
}

@Component("standardInterest")
class StandardInterestStrategy implements InterestStrategy {
    private static final double RATE = 0.035;
    @Override public double calculateInterest(double balance) { return balance * RATE; }
    @Override public String getDescription() { return "Standard 3.5% p.a."; }
}

@Component("premiumInterest")
class PremiumInterestStrategy implements InterestStrategy {
    private static final double RATE = 0.072;
    private static final double THRESHOLD = 10_000.00;
    @Override public double calculateInterest(double balance) {
        return balance >= THRESHOLD ? balance * RATE : 0;
    }
    @Override public String getDescription() { return "Premium 7.2% p.a. (R10,000+ balance)"; }
}
