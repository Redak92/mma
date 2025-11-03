package fr.uvsq.operateurs;

import java.util.*;
import fr.uvsq.utils.CsvUtils;

public class Projection {
    private final List<String> colonnes;

    public Projection(List<String> colonnes) {
        this.colonnes = colonnes;
    }

    /**
     * Applique la projection sur la relation donnée.
     * @param relation : liste de lignes, chaque ligne = map (colonne -> valeur)
     * @return nouvelle relation ne contenant que les colonnes demandées
     */
    public List<Map<String, String>> appliquer(List<Map<String, String>> relation) {
        List<Map<String, String>> resultat = new ArrayList<>();

        for (Map<String, String> ligne : relation) {
            Map<String, String> nouvelleLigne = new LinkedHashMap<>();
            for (String col : colonnes) {
                if (ligne.containsKey(col)) {
                    nouvelleLigne.put(col, ligne.get(col));
                } else {
                    
                    System.err.println("⚠️ Colonne inconnue : " + col);
                }
            }
            resultat.add(nouvelleLigne);
        }
        return resultat;
    }

    /**
     * Charge une table CSV, applique la projection et retourne le résultat.
     */
    public List<Map<String, String>> appliquerSurFichier(String cheminCsv) throws Exception {
        List<Map<String, String>> table = CsvUtils.lireCsv(cheminCsv);
        return appliquer(table);
    }

    /**
     * Sauvegarde le résultat dans un nouveau CSV
     */
    public void sauverResultat(List<Map<String, String>> resultat, String cheminSortie) throws Exception {
        CsvUtils.ecrireCsv(resultat, cheminSortie);
    }

    @Override
    public String toString() {
        return "Projection sur les colonnes : " + String.join(", ", colonnes);
    }
}
