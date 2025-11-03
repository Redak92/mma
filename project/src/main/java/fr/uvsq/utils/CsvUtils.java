package fr.uvsq.utils;

import fr.uvsq.Relation;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class CsvUtils {

    private static final String SEPARATEUR = ",";

    /**
     * Lit un CSV et retourne une liste de lignes.
     * Chaque ligne est une LinkedHashMap (colonne -> valeur) pour préserver l'ordre des colonnes.
     *
     * Format attendu :
     * header1,header2,header3
     * v11,v12,v13
     * v21,v22,v23
     */
    public static List<Map<String, String>> lireCsv(String cheminFichier) {
        List<String> lignes;
        try {
            lignes = Files.readAllLines(Path.of(cheminFichier));
        } catch (IOException e) {
            throw new RuntimeException("Impossible de lire le fichier : " + cheminFichier, e);
        }

        if (lignes.isEmpty()) {
            return Collections.emptyList();
        }

        
        String[] colonnesArray = lignes.get(0).split(SEPARATEUR, -1);
        List<String> colonnes = Arrays.stream(colonnesArray)
                .map(String::trim)
                .collect(Collectors.toList());

        
        List<Map<String, String>> result = lignes.stream()
                .skip(1)
                .filter(l -> !l.isBlank())
                .map(ligne -> {
                    String[] valeurs = ligne.split(SEPARATEUR, -1);
                    Map<String, String> map = new LinkedHashMap<>();
                    for (int i = 0; i < colonnes.size(); i++) {
                        String val = i < valeurs.length ? valeurs[i].trim() : "";
                        map.put(colonnes.get(i), val);
                    }
                    return map;
                })
                .collect(Collectors.toList());

        return result;
    }

    /**
     * Écrit une table (List<Map<String,String>>) dans un fichier CSV.
     * Les colonnes sont déduites de la première ligne (LinkedHashMap garantit l'ordre),
     * ou de la list "colonnes" si fournie.
     */
    public static void ecrireCsv(List<Map<String, String>> table, String cheminFichier) {
        if (table == null) {
            throw new IllegalArgumentException("Table fournie n'est pas initialisée (null).");
        }

        List<String> colonnes;
        if (table.isEmpty()) {
            
            try (PrintWriter pw = new PrintWriter(new FileWriter(cheminFichier))) {
                
            } catch (IOException e) {
                throw new RuntimeException("Erreur lors de l'écriture du fichier : " + cheminFichier, e);
            }
            return;
        } else {
            
            Map<String, String> premiere = table.get(0);
            colonnes = new ArrayList<>(premiere.keySet());
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(cheminFichier))) {
            
            pw.println(String.join(SEPARATEUR, colonnes));

            
            for (Map<String, String> ligne : table) {
                String ligneTexte = colonnes.stream()
                        .map(c -> ligne.getOrDefault(c, ""))
                        .collect(Collectors.joining(SEPARATEUR));
                pw.println(ligneTexte);
            }
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'écriture du fichier : " + cheminFichier, e);
        }
    }

    /**
     * Lit un fichier CSV et retourne un objet Relation (compatibilité avec Relation.java).
     * Réutilise lireCsv pour obtenir la liste de maps puis reconstruit la liste de colonnes.
     */
    public static Relation lireRelation(String cheminFichier) {
        List<Map<String, String>> table = lireCsv(cheminFichier);
        List<String> colonnes;
        if (table.isEmpty()) {
            colonnes = Collections.emptyList();
        } else {
            colonnes = new ArrayList<>(table.get(0).keySet());
        }
        return new Relation(colonnes, table);
    }

    /**
     * Affiche une relation (Relation) au format CSV dans la console.
     */
    public static void afficherRelation(Relation relation) {
        List<String> colonnes = relation.getColonnes();
        List<Map<String, String>> lignes = relation.getLignes();

        
        System.out.println(String.join(SEPARATEUR, colonnes));

        
        for (Map<String, String> ligne : lignes) {
            String ligneTexte = colonnes.stream()
                    .map(c -> ligne.getOrDefault(c, ""))
                    .collect(Collectors.joining(SEPARATEUR));
            System.out.println(ligneTexte);
        }

        System.out.println();
        System.out.println("→ " + lignes.size() + " ligne(s) affichée(s).");
    }

    /**
     * Écrit une Relation dans un fichier CSV (utilise ecrireCsv en interne).
     */
    public static void ecrireRelation(Relation relation, String cheminFichier) {
        List<Map<String, String>> table = relation.getLignes();
        
        
        List<Map<String, String>> tableOrdonnée = new ArrayList<>();
        for (Map<String, String> ligne : table) {
            Map<String, String> ligneOrd = new LinkedHashMap<>();
            for (String col : relation.getColonnes()) {
                ligneOrd.put(col, ligne.getOrDefault(col, ""));
            }
            tableOrdonnée.add(ligneOrd);
        }
        ecrireCsv(tableOrdonnée, cheminFichier);
    }
}
