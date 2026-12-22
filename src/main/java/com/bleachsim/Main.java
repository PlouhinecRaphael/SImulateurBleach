package com.bleachsim;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.charset.StandardCharsets;

import com.bleachsim.combat.Combat;
import com.bleachsim.combat.Equipe;
import com.bleachsim.combat.Journal;
import com.bleachsim.fabrique.Personnages;

/**
 * Point d'entrée : prépare deux équipes et lance le combat. Aucune règle ici.
 */
public class Main {

    /** Identifiant Windows de la code page UTF-8 (celui de « chcp 65001 »). */
    private static final int CODE_PAGE_UTF8 = 65001;

    public static void main(String[] args) {
        configurerConsoleUtf8();

        Equipe soulSociety = new Equipe("Soul Society",
                Personnages.ichigo(), Personnages.rukia(), Personnages.byakuya());
        Equipe huecoMundo = new Equipe("Hueco Mundo",
                Personnages.grimmjow(), Personnages.ulquiorra(), Personnages.hollow(1), Personnages.hollow(2));

        afficher(soulSociety);
        afficher(huecoMundo);
        System.out.println();

        new Combat(soulSociety, huecoMundo, Journal.console()).lancer();
    }

    /**
     * Les noms japonais (Hadō, Bakudō, Shunpo...) contiennent des lettres absentes
     * des code pages
     * Windows par défaut (Cp1252, Cp850). On écrit donc en UTF-8 et, sous Windows,
     * on demande à la
     * console d'interpréter ces octets en UTF-8 ; sinon « ō » s'afficherait « ┼ì ».
     */
    private static void configurerConsoleUtf8() {
        if (System.getProperty("os.name", "").startsWith("Windows")) {
            passerConsoleWindowsEnUtf8();
        }
        System.setOut(fluxUtf8(FileDescriptor.out));
        System.setErr(fluxUtf8(FileDescriptor.err));
    }

    /**
     * Appelle directement SetConsoleOutputCP (kernel32) grâce à l'API FFM de Java.
     * Lancer
     * « cmd /c chcp 65001 » ne suffit pas : Java démarre ce processus sans console,
     * donc chcp
     * modifie une autre console que la nôtre. La code page d'origine est rétablie à
     * la fin du
     * programme pour ne pas modifier le terminal de l'utilisateur.
     */
    private static void passerConsoleWindowsEnUtf8() {
        try {
            Linker linker = Linker.nativeLinker();
            SymbolLookup kernel32 = SymbolLookup.libraryLookup("kernel32", Arena.global());
            MethodHandle lireCodePage = linker.downcallHandle(
                    kernel32.findOrThrow("GetConsoleOutputCP"),
                    FunctionDescriptor.of(ValueLayout.JAVA_INT));
            MethodHandle changerCodePage = linker.downcallHandle(
                    kernel32.findOrThrow("SetConsoleOutputCP"),
                    FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT));

            int codePageOrigine = (int) lireCodePage.invokeExact();
            boolean aUneConsole = codePageOrigine != 0; // 0 : sortie redirigée, pas de console
            if (aUneConsole && codePageOrigine != CODE_PAGE_UTF8
                    && (int) changerCodePage.invokeExact(CODE_PAGE_UTF8) != 0) {
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    try {
                        changerCodePage.invoke(codePageOrigine);
                    } catch (Throwable e) {
                        // Le programme se termine : rien de plus à faire.
                    }
                }));
            }
        } catch (Throwable e) {
            // Accès natif refusé ou indisponible : on garde la console telle quelle.
        }
    }

    private static PrintStream fluxUtf8(FileDescriptor sortie) {
        return new PrintStream(new FileOutputStream(sortie), true, StandardCharsets.UTF_8);
    }

    private static void afficher(Equipe equipe) {
        System.out.println("* " + equipe.getNom());
        equipe.getMembres().forEach(membre -> System.out.println("   - " + membre));
    }}

    
    
        
    
    
    
        
    