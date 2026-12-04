package com.day6.bank;

/** Business exception raised when a debit exceeds the available balance. */
public class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
