package com.supportia.service;

import jakarta.ejb.ApplicationException;

/** Erreur métier : son message est affiché tel quel à l'utilisateur. */
@ApplicationException(rollback = true)
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}