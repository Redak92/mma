package fr.uvsq;

import fr.uvsq.operateurs.*;
import fr.uvsq.utils.CsvUtils;
import java.util.*;

public class MMA {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("""
                Utilisation :
                  java -jar mma.jar <operation> <fichier1> [<fichier2>] [<parametres>]
                
                Exemples :
                  java -jar mma.jar projection data/employes.csv nom,age
                  java -jar mma.jar selection data/employes.csv "salaire > 3000"
                  java -jar mma.jar jointure data/employes.csv data/departements.csv id_dept
            """);
            return;
        }

        String operation = args[0].toLowerCase();
        String fichier1 = args[1];
        Relation relation1 = CsvUtils.lireRelation(fichier1);

        Relation resultat = null;

        try {
            switch (operation) {
                case "projection" -> {
                    if (args.length < 3) {
                        System.err.println("Paramètre manquant : colonnes à projeter");
                        return;
                    }
                    List<String> colonnes = Arrays.asList(args[2].split(","));
                    List<Map<String, String>> lignesResultat = new Projection(colonnes).appliquer(relation1.getLignes());
                    resultat = new Relation(colonnes, lignesResultat);
                }
                case "selection" -> {
                    if (args.length < 3) {
                        System.err.println("Paramètre manquant : condition de sélection");
                        return;
                    }
                    String condition = args[2];
                    
                    String[] parts = condition.split("\\s+");
                    String colonne = parts[0];
                    String operateur = parts[1];
                    String valeur = parts[2];
                    
                    List<Map<String, String>> lignesResultat = new Selection(colonne, operateur, valeur).appliquer(relation1.getLignes());
                    resultat = new Relation(relation1.getColonnes(), lignesResultat);
                }
                case "jointure" -> {
                    if (args.length < 4) {
                        System.err.println("Paramètres manquants : fichier2 et colonne de jointure");
                        return;
                    }
                    String fichier2 = args[2];
                    String colonne = args[3];
                    Relation relation2 = CsvUtils.lireRelation(fichier2);
                    
                    List<Map<String, String>> lignesResultat = new Jointure(colonne, colonne).appliquer(relation1.getLignes(), relation2.getLignes());
                    
                    
                    List<String> nouvellesColonnes = new ArrayList<>(relation1.getColonnes());
                    for (String col : relation2.getColonnes()) {
                        if (!nouvellesColonnes.contains(col)) {
                            nouvellesColonnes.add(col);
                        }
                    }
                    resultat = new Relation(nouvellesColonnes, lignesResultat);
                }
                default -> System.err.println("Opération inconnue : " + operation);
            }

            if (resultat != null) {
                CsvUtils.afficherRelation(resultat);
            }

        } catch (Exception e) {
            System.err.println("Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
