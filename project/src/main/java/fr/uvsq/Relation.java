package fr.uvsq;

import java.util.*;
import java.util.stream.Collectors;

public class Relation {

    private final List<String> colonnes;
    private final List<Map<String, String>> lignes;

    public Relation(List<String> colonnes, List<Map<String, String>> lignes) {
        this.colonnes = List.copyOf(colonnes);
        this.lignes = List.copyOf(lignes);
    }

    public List<String> getColonnes() {
        return colonnes;
    }

    public List<Map<String, String>> getLignes() {
        return lignes;
    }

    public int taille() {
        return lignes.size();
    }

    
    public Relation projection(List<String> colonnesVoulues) {
        List<Map<String, String>> nouvellesLignes = lignes.stream()
                .map(ligne -> colonnesVoulues.stream()
                        .filter(ligne::containsKey)
                        .collect(Collectors.toMap(c -> c, ligne::get))
                )
                .collect(Collectors.toList());
        return new Relation(colonnesVoulues, nouvellesLignes);
    }

    
    public Relation selection(String colonne, String valeur) {
        List<Map<String, String>> lignesFiltrees = lignes.stream()
                .filter(ligne -> ligne.get(colonne).equals(valeur))
                .collect(Collectors.toList());
        return new Relation(colonnes, lignesFiltrees);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",", colonnes)).append("\n");
        for (Map<String, String> ligne : lignes) {
            sb.append(
                colonnes.stream()
                        .map(ligne::get)
                        .collect(Collectors.joining(","))
            ).append("\n");
        }
        return sb.toString();
    }
}
