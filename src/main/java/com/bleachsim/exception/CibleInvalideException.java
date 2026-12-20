package com.bleachsim.exception;

import java.io.Serial;

/** Levée quand la cible d'une attaque n'est pas valide (déjà K.O., ou l'attaquant lui-même). */
public class CibleInvalideException extends CombatException {

    @Serial
    private static final long serialVersionUID = 1L;

    public CibleInvalideException(String message) {
        super(message);
    }
}
