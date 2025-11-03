package fr.uvsq.operateurs;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe Selection.
 */
class SelectionTest {

  private List<Map<String, String>> relation;

  @BeforeEach
  void setUp() {
    relation = new ArrayList<>();

    Map<String, String> ligne1 = new LinkedHashMap<>();
    ligne1.put("nom", "Alice");
    ligne1.put("age", "22");
    ligne1.put("salaire", "3000");
    relation.add(ligne1);

    Map<String, String> ligne2 = new LinkedHashMap<>();
    ligne2.put("nom", "Bob");
    ligne2.put("age", "30");
    ligne2.put("salaire", "4500");
    relation.add(ligne2);

    Map<String, String> ligne3 = new LinkedHashMap<>();
    ligne3.put("nom", "Charlie");
    ligne3.put("age", "27");
    ligne3.put("salaire", "3200");
    relation.add(ligne3);
  }

  @Test
  void testSelectionEgaliteNumerique() {
    Selection selection = new Selection("age", "=", "22");
    List<Map<String, String>> resultat = selection.appliquer(relation);

    assertEquals(1, resultat.size());
    assertEquals("Alice", resultat.get(0).get("nom"));
  }

  @Test
  void testSelectionSuperieur() {
    Selection selection = new Selection("salaire", ">", "3000");
    List<Map<String, String>> resultat = selection.appliquer(relation);

    assertEquals(2, resultat.size());
    assertTrue(resultat.stream().anyMatch(l -> l.get("nom").equals("Bob")));
    assertTrue(resultat.stream().anyMatch(l -> l.get("nom").equals("Charlie")));
  }

  @Test
  void testSelectionInferieur() {
    Selection selection = new Selection("age", "<", "25");
    List<Map<String, String>> resultat = selection.appliquer(relation);

    assertEquals(1, resultat.size());
    assertEquals("Alice", resultat.get(0).get("nom"));
  }

  @Test
  void testSelectionSuperieurEgal() {
    Selection selection = new Selection("age", ">=", "27");
    List<Map<String, String>> resultat = selection.appliquer(relation);

    assertEquals(2, resultat.size());
  }

  @Test
  void testSelectionInferieurEgal() {
    Selection selection = new Selection("age", "<=", "22");
    List<Map<String, String>> resultat = selection.appliquer(relation);

    assertEquals(1, resultat.size());
    assertEquals("Alice", resultat.get(0).get("nom"));
  }

  @Test
  void testSelectionDifferent() {
    Selection selection = new Selection("age", "!=", "22");
    List<Map<String, String>> resultat = selection.appliquer(relation);

    assertEquals(2, resultat.size());
  }

  @Test
  void testSelectionEgaliteChaine() {
    Selection selection = new Selection("nom", "=", "Bob");
    List<Map<String, String>> resultat = selection.appliquer(relation);

    assertEquals(1, resultat.size());
    assertEquals("Bob", resultat.get(0).get("nom"));
  }

  @Test
  void testSelectionChaineCaseInsensitive() {
    Selection selection = new Selection("nom", "=", "bob");
    List<Map<String, String>> resultat = selection.appliquer(relation);

    assertEquals(1, resultat.size());
    assertEquals("Bob", resultat.get(0).get("nom"));
  }

  @Test
  void testSelectionAucunResultat() {
    Selection selection = new Selection("age", ">", "100");
    List<Map<String, String>> resultat = selection.appliquer(relation);

    assertEquals(0, resultat.size());
  }

  @Test
  void testSelectionColonneInexistante() {
    Selection selection = new Selection("inexistant", "=", "valeur");
    List<Map<String, String>> resultat = selection.appliquer(relation);

    assertEquals(0, resultat.size());
  }

  @Test
  void testSelectionAvecQuotes() {
    Selection selection = new Selection("nom", "=", "'Alice'");
    List<Map<String, String>> resultat = selection.appliquer(relation);

    assertEquals(1, resultat.size());
    assertEquals("Alice", resultat.get(0).get("nom"));
  }

  @Test
  void testToString() {
    Selection selection = new Selection("age", ">", "25");
    String str = selection.toString();

    assertTrue(str.contains("age"));
    assertTrue(str.contains(">"));
    assertTrue(str.contains("25"));
  }
}