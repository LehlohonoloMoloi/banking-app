package com.banking.strategy;

public interface InterestStrategy {
    double calculateInterest(double balance);
    String getDescription();
}
