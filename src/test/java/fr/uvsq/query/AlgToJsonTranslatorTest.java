package fr.uvsq.query;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour AlgToJsonTranslator.
 */
class AlgToJsonTranslatorTest {

  @Test
  void testTraductionProjectionSimple() {
    String alg = """
        users: users.csv
        
        R = PROJ users nom age
        """;

    AlgToJsonTranslator translator = new AlgToJsonTranslator();
    String json = translator.traduire(alg);

    Gson gson = new Gson();
    JsonObject resultat = gson.fromJson(json, JsonObject.class);

    assertTrue(resultat.has("tables"));
    assertTrue(resultat.has("plan"));
    assertEquals("PROJECT", resultat.getAsJsonObject("plan").get("type").getAsString());
  }

  @Test
  void testTraductionSelectionSimple() {
    String alg = """
        users: users.csv
        
        R = SELECT users age < 25
        """;

    AlgToJsonTranslator translator = new AlgToJsonTranslator();
    String json = translator.traduire(alg);

    Gson gson = new Gson();
    JsonObject resultat = gson.fromJson(json, JsonObject.class);

    JsonObject plan = resultat.getAsJsonObject("plan");
    assertEquals("SELECT", plan.get("type").getAsString());
    assertEquals("age < 25", plan.get("predicate").getAsString());
  }

  @Test
  void testTraductionJointure() {
    String alg = """
        users: users.csv
        orders: orders.csv
        
        R = JOIN users orders id user_id
        """;

    AlgToJsonTranslator translator = new AlgToJsonTranslator();
    String json = translator.traduire(alg);

    Gson gson = new Gson();
    JsonObject resultat = gson.fromJson(json, JsonObject.class);

    JsonObject plan = resultat.getAsJsonObject("plan");
    assertEquals("JOIN", plan.get("type").getAsString());
    assertEquals("id", plan.get("onLeft").getAsString());
    assertEquals("user_id", plan.get("onRight").getAsString());
  }

  @Test
  void testTraductionComposee() {
    String alg = """
        users: users.csv
        
        R1 = SELECT users age < 25
        R = PROJ R1 nom
        """;

    AlgToJsonTranslator translator = new AlgToJsonTranslator();
    String json = translator.traduire(alg);

    Gson gson = new Gson();
    JsonObject resultat = gson.fromJson(json, JsonObject.class);

    JsonObject plan = resultat.getAsJsonObject("plan");
    assertEquals("PROJECT", plan.get("type").getAsString());

    JsonObject input = plan.getAsJsonObject("input");
    assertEquals("SELECT", input.get("type").getAsString());
  }

  @Test
  void testTraductionAvecPlusieursVariables() {
    String alg = """
        users: users.csv
        orders: orders.csv
        
        R1 = PROJ users id nom
        R2 = JOIN R1 orders id user_id
        R = PROJ R2 nom amount
        """;

    AlgToJsonTranslator translator = new AlgToJsonTranslator();
    String json = translator.traduire(alg);

    Gson gson = new Gson();
    JsonObject resultat = gson.fromJson(json, JsonObject.class);

    // Vérification de la structure imbriquée
    JsonObject plan = resultat.getAsJsonObject("plan");
    assertEquals("PROJECT", plan.get("type").getAsString());

    JsonObject join = plan.getAsJsonObject("input");
    assertEquals("JOIN", join.get("type").getAsString());

    JsonObject proj = join.getAsJsonObject("left");
    assertEquals("PROJECT", proj.get("type").getAsString());
  }

  @Test
  void testTraductionTables() {
    String alg = """
        users: users.csv
        orders: orders.csv
        products: products.csv
        
        R = PROJ users nom
        """;

    AlgToJsonTranslator translator = new AlgToJsonTranslator();
    String json = translator.traduire(alg);

    Gson gson = new Gson();
    JsonObject resultat = gson.fromJson(json, JsonObject.class);

    JsonObject tables = resultat.getAsJsonObject("tables");
    assertEquals(3, tables.size());
    assertEquals("users.csv", tables.get("users").getAsString());
    assertEquals("orders.csv", tables.get("orders").getAsString());
    assertEquals("products.csv", tables.get("products").getAsString());
  }

  @Test
  void testTraductionLignesVides() {
    String alg = """
        users: users.csv
        
        
        R = PROJ users nom
        
        """;

    AlgToJsonTranslator translator = new AlgToJsonTranslator();
    String json = translator.traduire(alg);

    assertNotNull(json);
    assertTrue(json.contains("PROJECT"));
  }

  @Test
  void testTraductionProjectAlias() {
    String alg = """
        users: users.csv
        
        R = PROJECT users nom age
        """;

    AlgToJsonTranslator translator = new AlgToJsonTranslator();
    String json = translator.traduire(alg);

    Gson gson = new Gson();
    JsonObject resultat = gson.fromJson(json, JsonObject.class);

    assertEquals("PROJECT", resultat.getAsJsonObject("plan").get("type").getAsString());
  }

  @Test
  void testTraductionVariableInconnue() {
    String alg = """
        users: users.csv
        
        R = PROJ inexistant nom
        """;

    AlgToJsonTranslator translator = new AlgToJsonTranslator();

    assertThrows(IllegalArgumentException.class, () -> {
      translator.traduire(alg);
    });
  }
}