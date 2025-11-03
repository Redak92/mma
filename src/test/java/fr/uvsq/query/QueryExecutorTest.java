package fr.uvsq.query;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import fr.uvsq.Relation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour QueryExecutor.
 */
class QueryExecutorTest {

  @TempDir
  Path tempDir;

  private Path usersFile;
  private Path ordersFile;

  @BeforeEach
  void setUp() throws IOException {
    // Création du fichier users.csv
    usersFile = tempDir.resolve("users.csv");
    Files.writeString(usersFile, """
        id,name,age
        1,Alice,22
        2,Bob,30
        3,Charlie,27
        """);

    // Création du fichier orders.csv
    ordersFile = tempDir.resolve("orders.csv");
    Files.writeString(ordersFile, """
        user_id,amount
        1,100
        1,200
        2,150
        """);
  }

  @Test
  void testExecuterScan() {
    String jsonQuery = """
        {
          "tables": {
            "users": "%s"
          },
          "plan": {
            "type": "SCAN",
            "table": "users"
          }
        }
        """.formatted(usersFile.toString());

    Gson gson = new Gson();
    JsonObject requete = gson.fromJson(jsonQuery, JsonObject.class);

    QueryExecutor executor = new QueryExecutor();
    Relation resultat = executor.executer(requete);

    assertEquals(3, resultat.taille());
    assertTrue(resultat.getColonnes().contains("name"));
  }

  @Test
  void testExecuterProjection() {
    String jsonQuery = """
        {
          "tables": {
            "users": "%s"
          },
          "plan": {
            "type": "PROJECT",
            "columns": ["name", "age"],
            "input": {
              "type": "SCAN",
              "table": "users"
            }
          }
        }
        """.formatted(usersFile.toString());

    Gson gson = new Gson();
    JsonObject requete = gson.fromJson(jsonQuery, JsonObject.class);

    QueryExecutor executor = new QueryExecutor();
    Relation resultat = executor.executer(requete);

    assertEquals(3, resultat.taille());
    assertEquals(2, resultat.getColonnes().size());
    assertTrue(resultat.getColonnes().contains("name"));
    assertFalse(resultat.getColonnes().contains("id"));
  }

  @Test
  void testExecuterSelection() {
    String jsonQuery = """
        {
          "tables": {
            "users": "%s"
          },
          "plan": {
            "type": "SELECT",
            "predicate": "age < 25",
            "input": {
              "type": "SCAN",
              "table": "users"
            }
          }
        }
        """.formatted(usersFile.toString());

    Gson gson = new Gson();
    JsonObject requete = gson.fromJson(jsonQuery, JsonObject.class);

    QueryExecutor executor = new QueryExecutor();
    Relation resultat = executor.executer(requete);

    assertEquals(1, resultat.taille());
    assertEquals("Alice", resultat.getLignes().get(0).get("name"));
  }

  @Test
  void testExecuterProjectionEtSelection() {
    String jsonQuery = """
        {
          "tables": {
            "users": "%s"
          },
          "plan": {
            "type": "PROJECT",
            "columns": ["name"],
            "input": {
              "type": "SELECT",
              "predicate": "age < 25",
              "input": {
                "type": "SCAN",
                "table": "users"
              }
            }
          }
        }
        """.formatted(usersFile.toString());

    Gson gson = new Gson();
    JsonObject requete = gson.fromJson(jsonQuery, JsonObject.class);

    QueryExecutor executor = new QueryExecutor();
    Relation resultat = executor.executer(requete);

    assertEquals(1, resultat.taille());
    assertEquals(1, resultat.getColonnes().size());
    assertEquals("Alice", resultat.getLignes().get(0).get("name"));
  }

  @Test
  void testExecuterJointure() {
    String jsonQuery = """
        {
          "tables": {
            "users": "%s",
            "orders": "%s"
          },
          "plan": {
            "type": "JOIN",
            "left": {
              "type": "SCAN",
              "table": "users"
            },
            "right": {
              "type": "SCAN",
              "table": "orders"
            },
            "onLeft": "id",
            "onRight": "user_id"
          }
        }
        """.formatted(usersFile.toString(), ordersFile.toString());

    Gson gson = new Gson();
    JsonObject requete = gson.fromJson(jsonQuery, JsonObject.class);

    QueryExecutor executor = new QueryExecutor();
    Relation resultat = executor.executer(requete);

    assertEquals(3, resultat.taille()); // 2 commandes Alice + 1 Bob
  }

  @Test
  void testExecuterRequeteComplexe() {
    String jsonQuery = """
        {
          "tables": {
            "users": "%s",
            "orders": "%s"
          },
          "plan": {
            "type": "PROJECT",
            "columns": ["name", "amount"],
            "input": {
              "type": "JOIN",
              "left": {
                "type": "PROJECT",
                "columns": ["id", "name"],
                "input": {
                  "type": "SCAN",
                  "table": "users"
                }
              },
              "right": {
                "type": "SCAN",
                "table": "orders"
              },
              "onLeft": "id",
              "onRight": "user_id"
            }
          }
        }
        """.formatted(usersFile.toString(), ordersFile.toString());

    Gson gson = new Gson();
    JsonObject requete = gson.fromJson(jsonQuery, JsonObject.class);

    QueryExecutor executor = new QueryExecutor();
    Relation resultat = executor.executer(requete);

    assertEquals(3, resultat.taille());
    assertEquals(2, resultat.getColonnes().size());
    assertTrue(resultat.getColonnes().contains("name"));
    assertTrue(resultat.getColonnes().contains("amount"));
  }

  @Test
  void testTableInconnue() {
    String jsonQuery = """
        {
          "tables": {
            "users": "%s"
          },
          "plan": {
            "type": "SCAN",
            "table": "inexistant"
          }
        }
        """.formatted(usersFile.toString());

    Gson gson = new Gson();
    JsonObject requete = gson.fromJson(jsonQuery, JsonObject.class);

    QueryExecutor executor = new QueryExecutor();
    assertThrows(IllegalArgumentException.class, () -> {
      executor.executer(requete);
    });
  }

  @Test
  void testOperateurInconnu() {
    String jsonQuery = """
        {
          "tables": {
            "users": "%s"
          },
          "plan": {
            "type": "UNKNOWN_OP",
            "table": "users"
          }
        }
        """.formatted(usersFile.toString());

    Gson gson = new Gson();
    JsonObject requete = gson.fromJson(jsonQuery, JsonObject.class);

    QueryExecutor executor = new QueryExecutor();
    assertThrows(IllegalArgumentException.class, () -> {
      executor.executer(requete);
    });
  }
}