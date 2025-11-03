package fr.uvsq.operateurs;

import fr.uvsq.utils.CsvUtils;
import java.util.*;
import java.util.function.Predicate;

public class Selection {
    private final String colonne;
    private final String operateur;
    private final String valeur;

    /**
     * Exemple : new Selection("age", ">", "20");
     */
    public Selection(String colonne, String operateur, String valeur) {
        this.colonne = colonne.trim();
        this.operateur = operateur.trim();
        this.valeur = valeur.trim().replaceAll("^'|'$", ""); 
    }

    /**
     * Applique la sélection sur une table (List<Map<String, String>>)
     */
    public List<Map<String, String>> appliquer(List<Map<String, String>> relation) {
        Predicate<Map<String, String>> filtre = ligne -> {
            String val = ligne.get(colonne);
            if (val == null) return false;

            try {
                double valNum = Double.parseDouble(val);
                double condNum = Double.parseDouble(valeur);
                return switch (operateur) {
                    case "=" -> valNum == condNum;
                    case ">" -> valNum > condNum;
                    case "<" -> valNum < condNum;
                    case ">=" -> valNum >= condNum;
                    case "<=" -> valNum <= condNum;
                    case "!=" -> valNum != condNum;
                    default -> false;
                };
            } catch (NumberFormatException e) {
                
                return switch (operateur) {
                    case "=" -> val.equalsIgnoreCase(valeur);
                    case "!=" -> !val.equalsIgnoreCase(valeur);
                    default -> false; 
                };
            }
        };

        List<Map<String, String>> resultat = new ArrayList<>();
        for (Map<String, String> ligne : relation) {
            if (filtre.test(ligne)) {
                resultat.add(new LinkedHashMap<>(ligne));
            }
        }
        return resultat;
    }

    /**
     * Charge un CSV, applique la sélection, et renvoie le résultat.
     */
    public List<Map<String, String>> appliquerSurFichier(String cheminCsv) throws Exception {
        List<Map<String, String>> table = CsvUtils.lireCsv(cheminCsv);
        return appliquer(table);
    }

    /**
     * Sauvegarde le résultat dans un nouveau fichier CSV.
     */
    public void sauverResultat(List<Map<String, String>> resultat, String cheminSortie) throws Exception {
        CsvUtils.ecrireCsv(resultat, cheminSortie);
    }

    @Override
    public String toString() {
        return "Selection : " + colonne + " " + operateur + " " + valeur;
    }
}
