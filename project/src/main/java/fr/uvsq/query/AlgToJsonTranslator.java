package fr.uvsq.query;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.*;

/**
 * Traduit un fichier .alg (format impératif) en JSON (format déclaratif).
 */
public class AlgToJsonTranslator {

  private final Map<String, String> tables = new HashMap<>();
  private final Map<String, JsonObject> variables = new HashMap<>();

  /**
   * Traduit le contenu d'un fichier .alg en JSON.
   * @param contenuAlg Contenu du fichier .alg
   * @return String JSON formatée
   */
  public String traduire(String contenuAlg) {
    String[] lignes = contenuAlg.split("\n");
    JsonObject derniereVariable = null;

    for (String ligne : lignes) {
      ligne = ligne.trim();
      if (ligne.isEmpty()) {
        continue;
      }

      if (ligne.contains(":") && !ligne.contains("=")) {
        // Déclaration de table: users: users.csv
        String[] parts = ligne.split(":");
        tables.put(parts[0].trim(), parts[1].trim());
      } else if (ligne.contains("=")) {
        // Opération: R1 = SELECT users age < 25
        derniereVariable = traiterOperation(ligne);
      }
    }

    // Construction du JSON final
    JsonObject requete = new JsonObject();

    JsonObject tablesJson = new JsonObject();
    for (Map.Entry<String, String> entry : tables.entrySet()) {
      tablesJson.addProperty(entry.getKey(), entry.getValue());
    }
    requete.add("tables", tablesJson);
    requete.add("plan", derniereVariable);

    Gson gson = new GsonBuilder().setPrettyPrinting().create();
    return gson.toJson(requete);
  }

  /**
   * Traite une ligne d'opération (R1 = OP ...).
   */
  private JsonObject traiterOperation(String ligne) {
    String[] parts = ligne.split("=", 2);
    String varName = parts[0].trim();
    String operation = parts[1].trim();

    String[] tokens = operation.split("\\s+");
    String operateur = tokens[0].toUpperCase();

    JsonObject noeud = switch (operateur) {
      case "PROJ", "PROJECT" -> construireProjection(tokens);
      case "SELECT" -> construireSelection(tokens);
      case "JOIN" -> construireJointure(tokens);
      default -> throw new IllegalArgumentException("Opérateur inconnu: " + operateur);
    };

    variables.put(varName, noeud);
    return noeud;
  }

  /**
   * Construit un nœud PROJECTION.
   * Format: PROJ table/var col1 col2 ...
   */
  private JsonObject construireProjection(String[] tokens) {
    JsonObject noeud = new JsonObject();
    noeud.addProperty("type", "PROJECT");

    // Colonnes (tout sauf opérateur et source)
    JsonArray colonnes = new JsonArray();
    for (int i = 2; i < tokens.length; i++) {
      colonnes.add(tokens[i]);
    }
    noeud.add("columns", colonnes);

    // Input (table ou variable)
    noeud.add("input", resolveInput(tokens[1]));

    return noeud;
  }

  /**
   * Construit un nœud SELECT.
   * Format: SELECT table/var colonne operateur valeur
   */
  private JsonObject construireSelection(String[] tokens) {
    JsonObject noeud = new JsonObject();
    noeud.addProperty("type", "SELECT");

    // Prédicat: colonne operateur valeur
    String predicate = tokens[2] + " " + tokens[3] + " " + tokens[4];
    noeud.addProperty("predicate", predicate);

    // Input
    noeud.add("input", resolveInput(tokens[1]));

    return noeud;
  }

  /**
   * Construit un nœud JOIN.
   * Format: JOIN table1/var1 table2/var2 col1 col2
   */
  private JsonObject construireJointure(String[] tokens) {
    JsonObject noeud = new JsonObject();
    noeud.addProperty("type", "JOIN");

    noeud.add("left", resolveInput(tokens[1]));
    noeud.add("right", resolveInput(tokens[2]));

    noeud.addProperty("onLeft", tokens[3]);
    noeud.addProperty("onRight", tokens[4]);

    return noeud;
  }

  /**
   * Résout une entrée: soit une table (SCAN), soit une variable existante.
   */
  private JsonObject resolveInput(String nom) {
    if (variables.containsKey(nom)) {
      return variables.get(nom);
    } else if (tables.containsKey(nom)) {
      JsonObject scan = new JsonObject();
      scan.addProperty("type", "SCAN");
      scan.addProperty("table", nom);
      return scan;
    } else {
      throw new IllegalArgumentException("Table ou variable inconnue: " + nom);
    }
  }
}