package com.bleachsim.modele;

import com.bleachsim.exception.ReiatsuInsuffisantException;

/**
 * Capacité de « libérer » une forme plus puissante (règle R10 : shikai, bankai, resurreccion...).
 *
 * <p>Interface volontairement petite : elle ne décrit qu'une capacité, pas un type de combattant.
 */
public interface Liberable {

    /** Reste-t-il une forme à libérer ? (ne tient pas compte du reiatsu disponible) */
    boolean peutLiberer();

    /**
     * Libère la forme suivante et consomme le reiatsu nécessaire.
     *
     * @throws ReiatsuInsuffisantException si le combattant n'a pas assez de reiatsu
     * @throws IllegalStateException s'il n'y a plus rien à libérer
     */
    void liberer() throws ReiatsuInsuffisantException;

    /** Nom de la forme actuelle, pour le journal : « Pantera », « Tensa Zangetsu (BANKAI) »... */
    String getNomForme();

    /** Tente une libération SANS lever d'exception. @return true si la libération a eu lieu. */
    default boolean essayerLiberer() {
        if (!peutLiberer()) {
            return false;
        }
        try {
            liberer();
            return true;
        } catch (ReiatsuInsuffisantException e) {
            return false;
        }
    }
}
