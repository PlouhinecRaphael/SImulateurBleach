package com.bleachsim.exception;

import java.io.Serial;

/** Levée quand un combattant n'a pas assez de reiatsu pour une action. Conserve les valeurs en cause. */
public class ReiatsuInsuffisantException extends CombatException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int requis;
    private final int disponible;

    public ReiatsuInsuffisantException(String nomCombattant, int requis, int disponible) {
        super(String.format("%s n'a pas assez de reiatsu : %d requis, %d disponible",
                nomCombattant, requis, disponible));
        this.requis = requis;
        this.disponible = disponible;
    }

    public int getRequis() {
        return requis;
    }

    public int getDisponible() {
        return disponible;
    }
}
