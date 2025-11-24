package com.bankingsystem.model;

public class CreateAccountRequest {

    private String holderName;

    public CreateAccountRequest() {
    }

    public CreateAccountRequest(String holderName) {
        this.holderName = holderName;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }
}
