package fr.uvsq;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import fr.uvsq.query.QueryExecutor;
import fr.uvsq.query.AlgToJsonTranslator;
import fr.uvsq.utils.CsvUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Point d'entrée principal du Mini Moteur Algébrique (MMA).
 * Gère l'exécution des requêtes JSON et la traduction .alg → .json
 */
public class MMA {

  /**
   * Méthode principale.
   * @param args arguments de la ligne de commande
   */
  public static void main(String[] args) {
    if (args.length < 1) {
      System.err.println("Usage: java -jar mma.jar <fichier_requete>");
      System.err.println("  Fichier peut être .json (exécution) ou .alg (traduction)");
      return;
    }

    String fichierRequete = args[0];

    try {
      if (fichierRequete.endsWith(".alg")) {
        
        traduireAlgVersJson(fichierRequete);
      } else if (fichierRequete.endsWith(".json")) {
        
        executerRequeteJson(fichierRequete);
      } else {
        System.err.println("Extension de fichier non supportée: " + fichierRequete);
        System.err.println("Utilisez .json ou .alg");
      }
    } catch (Exception e) {
      System.err.println("Erreur: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * Exécute une requête au format JSON.
   */
  private static void executerRequeteJson(String fichierRequete) throws IOException {
    String contenuJson = Files.readString(Path.of(fichierRequete));
    Gson gson = new Gson();
    JsonObject requete = gson.fromJson(contenuJson, JsonObject.class);

    QueryExecutor executor = new QueryExecutor();
    Relation resultat = executor.executer(requete);

    
    Path dirResults = Path.of("results");
    if (!Files.exists(dirResults)) {
      Files.createDirectories(dirResults);
    }

    
    String cheminSortie = "results/output.csv";
    CsvUtils.ecrireRelation(resultat, cheminSortie);
    System.out.println("Résultat écrit dans " + cheminSortie);
  }

  /**
   * Traduit un fichier .alg en .json.
   */
  private static void traduireAlgVersJson(String fichierAlg) throws IOException {
    String contenuAlg = Files.readString(Path.of(fichierAlg));
    AlgToJsonTranslator translator = new AlgToJsonTranslator();
    String json = translator.traduire(contenuAlg);

    
    String fichierJson = fichierAlg.replace(".alg", ".json");
    Files.writeString(Path.of(fichierJson), json);

    System.out.println("Traduction en " + fichierJson);
  }
}