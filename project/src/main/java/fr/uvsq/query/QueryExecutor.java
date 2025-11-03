package fr.uvsq.query;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.uvsq.Relation;
import fr.uvsq.operateurs.Jointure;
import fr.uvsq.operateurs.Projection;
import fr.uvsq.operateurs.Selection;
import fr.uvsq.utils.CsvUtils;

import java.util.*;

/**
 * Exécute une requête algébrique au format JSON.
 * Approche fonctionnelle: évaluation récursive de l'arbre d'opérateurs.
 */
public class QueryExecutor {

  private Map<String, String> tables;

  /**
   * Exécute une requête JSON et retourne le résultat.
   * @param requete Objet JSON contenant "tables" et "plan"
   * @return Relation résultante
   */
  public Relation executer(JsonObject requete) {
    // Chargement de la table de correspondance tables
    this.tables = new HashMap<>();
    JsonObject tablesJson = requete.getAsJsonObject("tables");
    for (String nomTable : tablesJson.keySet()) {
      tables.put(nomTable, tablesJson.get(nomTable).getAsString());
    }

    // Évaluation du plan d'exécution
    JsonObject plan = requete.getAsJsonObject("plan");
    return evaluerPlan(plan);
  }

  /**
   * Évaluation récursive d'un nœud du plan.
   * @param noeud Nœud JSON représentant un opérateur
   * @return Relation résultante
   */
  private Relation evaluerPlan(JsonObject noeud) {
    String type = noeud.get("type").getAsString();

    return switch (type) {
      case "SCAN" -> evaluerScan(noeud);
      case "PROJECT" -> evaluerProject(noeud);
      case "SELECT" -> evaluerSelect(noeud);
      case "JOIN" -> evaluerJoin(noeud);
      default -> throw new IllegalArgumentException("Type d'opérateur inconnu: " + type);
    };
  }

  /**
   * SCAN: charge une table depuis un fichier CSV.
   */
  private Relation evaluerScan(JsonObject noeud) {
    String nomTable = noeud.get("table").getAsString();
    String fichier = tables.get(nomTable);
    if (fichier == null) {
      throw new IllegalArgumentException("Table inconnue: " + nomTable);
    }
    return CsvUtils.lireRelation(fichier);
  }

  /**
   * PROJECT: projection sur certaines colonnes.
   */
  private Relation evaluerProject(JsonObject noeud) {
    // Évaluation récursive de l'entrée
    Relation input = evaluerPlan(noeud.getAsJsonObject("input"));

    // Extraction des colonnes
    JsonArray colonnesJson = noeud.getAsJsonArray("columns");
    List<String> colonnes = new ArrayList<>();
    for (JsonElement col : colonnesJson) {
      colonnes.add(col.getAsString());
    }

    // Application de la projection
    Projection projection = new Projection(colonnes);
    List<Map<String, String>> resultat = projection.appliquer(input.getLignes());
    return new Relation(colonnes, resultat);
  }

  /**
   * SELECT: sélection selon un prédicat.
   */
  private Relation evaluerSelect(JsonObject noeud) {
    Relation input = evaluerPlan(noeud.getAsJsonObject("input"));

    String predicate = noeud.get("predicate").getAsString();
    String[] parts = predicate.split("\\s+");

    if (parts.length != 3) {
      throw new IllegalArgumentException("Prédicat invalide: " + predicate);
    }

    String colonne = parts[0];
    String operateur = parts[1];
    String valeur = parts[2];

    Selection selection = new Selection(colonne, operateur, valeur);
    List<Map<String, String>> resultat = selection.appliquer(input.getLignes());
    return new Relation(input.getColonnes(), resultat);
  }

  /**
   * JOIN: jointure entre deux relations.
   */
  private Relation evaluerJoin(JsonObject noeud) {
    Relation left = evaluerPlan(noeud.getAsJsonObject("left"));
    Relation right = evaluerPlan(noeud.getAsJsonObject("right"));

    String onLeft = noeud.get("onLeft").getAsString();
    String onRight = noeud.get("onRight").getAsString();

    Jointure jointure = new Jointure(onLeft, onRight);
    List<Map<String, String>> resultat = jointure.appliquer(
        left.getLignes(),
        right.getLignes()
    );

    // Fusion des colonnes (sans doublons)
    List<String> colonnes = new ArrayList<>(left.getColonnes());
    for (String col : right.getColonnes()) {
      if (!colonnes.contains(col)) {
        colonnes.add(col);
      } else {
        colonnes.add("R2_" + col);
      }
    }

    return new Relation(colonnes, resultat);
  }
}