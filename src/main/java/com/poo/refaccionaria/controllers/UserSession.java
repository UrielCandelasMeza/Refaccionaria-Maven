package com.poo.refaccionaria.controllers;

/**
 * Contexto de la sesion actual: recuerda que usuario esta logueado
 * para que el router pueda decidir que vista mostrar.
 */
public class UserSession {

    private String currentEmail;

    public String getCurrentEmail() {
        return currentEmail;
    }

    public void setCurrentEmail(String currentEmail) {
        this.currentEmail = currentEmail;
    }

    public boolean isLoggedIn() {
        return currentEmail != null && !currentEmail.isBlank();
    }

    public void clear() {
        this.currentEmail = null;
    }
}
