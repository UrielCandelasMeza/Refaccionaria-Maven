package com.poo.refaccionaria.controllers;

public class TicketContext {
    private String currentSaleId;

    public String getCurrentSaleId() {
        return currentSaleId;
    }

    public void setCurrentSaleId(String currentSaleId) {
        this.currentSaleId = currentSaleId;
    }

    public void clear() {
        this.currentSaleId = null;
    }
}
