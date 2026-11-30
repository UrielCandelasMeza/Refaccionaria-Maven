package com.poo.refaccionaria.controllers;

import javafx.util.Callback;

import java.util.Map;
import java.util.HashMap;
import java.util.function.Supplier;

public class ViewRegistry {

    private final Map<Class<?>, Supplier<?>> providers = new HashMap<>();

    public <T> void register(Class<T> controllerClass, Supplier<T> supplier) {
        providers.put(controllerClass, supplier);
    }

    public Callback<Class<?>, Object> controllerFactory() {
        return clazz -> {
            Supplier<?> supplier = providers.get(clazz);
            if (supplier != null) {
                return supplier.get();
            }
            try {
                return clazz.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException("No se pudo instanciar: " + e);
            }
        };
    }
}
