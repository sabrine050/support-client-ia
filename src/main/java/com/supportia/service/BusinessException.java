package com.supportia.service;
import jakarta.ejb.ApplicationException;
public class BusinessException extends RuntimeException{
    public BusinessException(String messgae){
        super(messgae);
    }
}
