package com.bleachsim.exception;

import java.io.Serial;

/** Racine des erreurs « métier » du simulateur (exception contrôlée : le compilateur oblige à la gérer). */
public class CombatException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public CombatException(String message) {
        super(message);
    }
}
