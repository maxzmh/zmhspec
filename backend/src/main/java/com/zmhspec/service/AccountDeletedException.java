package com.zmhspec.service;

import lombok.Getter;

@Getter
public class AccountDeletedException extends RuntimeException {

    private final Long userId;

    public AccountDeletedException(String message, Long userId) {
        super(message);
        this.userId = userId;
    }
}
