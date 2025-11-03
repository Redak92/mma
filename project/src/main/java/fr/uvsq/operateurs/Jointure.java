package fr.uvsq.operateurs;

import fr.uvsq.utils.CsvUtils;
import java.util.*;

public class Jointure {
    private final String colonneGauche;
    private final String colonneDroite;

    /**
     * Exemple : new Jointure("id_etudiant", "etudiant_id");
     */
    public Jointure(String colonneGauche, String colonneDroite) {
        this.colonneGauche = colonneGauche.trim();
        this.colonneDroite = colonneDroite.trim();
    }

    /**
     * Applique une jointure naturelle (équijointure) entre deux relations.
     * Chaque relation est représentée par une liste de maps (colonne -> valeur).
     */
    public List<Map<String, String>> appliquer(List<Map<String, String>> relationGauche,
                                               List<Map<String, String>> relationDroite) {

        List<Map<String, String>> resultat = new ArrayList<>();

        for (Map<String, String> ligneG : relationGauche) {
            String valeurJoin = ligneG.get(colonneGauche);
            if (valeurJoin == null) continue;

            for (Map<String, String> ligneD : relationDroite) {
                String valeurD = ligneD.get(colonneDroite);
                if (valeurD != null && valeurD.equals(valeurJoin)) {
                    
                    Map<String, String> nouvelleLigne = new LinkedHashMap<>();

                    
                    for (Map.Entry<String, String> e : ligneG.entrySet()) {
                        nouvelleLigne.put(e.getKey(), e.getValue());
                    }

                    
                    for (Map.Entry<String, String> e : ligneD.entrySet()) {
                        String cle = e.getKey();
                        if (nouvelleLigne.containsKey(cle)) {
                            cle = "R2_" + cle; 
                        }
                        nouvelleLigne.put(cle, e.getValue());
                    }

                    resultat.add(nouvelleLigne);
                }
            }
        }

        return resultat;
    }

    /**
     * Charge deux fichiers CSV, effectue la jointure et retourne le résultat.
     */
    public List<Map<String, String>> appliquerSurFichiers(String fichierGauche, String fichierDroite) throws Exception {
        List<Map<String, String>> gauche = CsvUtils.lireCsv(fichierGauche);
        List<Map<String, String>> droite = CsvUtils.lireCsv(fichierDroite);
        return appliquer(gauche, droite);
    }

    /**
     * Sauvegarde le résultat dans un nouveau CSV.
     */
    public void sauverResultat(List<Map<String, String>> resultat, String cheminSortie) throws Exception {
        CsvUtils.ecrireCsv(resultat, cheminSortie);
    }

    @Override
    public String toString() {
        return "Jointure sur " + colonneGauche + " = " + colonneDroite;
    }
}
