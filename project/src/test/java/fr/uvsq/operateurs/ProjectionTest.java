package fr.uvsq.operateurs;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe Projection.
 */
class ProjectionTest {

  private List<Map<String, String>> relation;

  @BeforeEach
  void setUp() {
    relation = new ArrayList<>();

    Map<String, String> ligne1 = new LinkedHashMap<>();
    ligne1.put("id", "1");
    ligne1.put("nom", "Alice");
    ligne1.put("age", "25");
    ligne1.put("ville", "Paris");
    relation.add(ligne1);

    Map<String, String> ligne2 = new LinkedHashMap<>();
    ligne2.put("id", "2");
    ligne2.put("nom", "Bob");
    ligne2.put("age", "30");
    ligne2.put("ville", "Lyon");
    relation.add(ligne2);
  }

  @Test
  void testProjectionDeuxColonnes() {
    List<String> colonnes = Arrays.asList("nom", "age");
    Projection projection = new Projection(colonnes);

    List<Map<String, String>> resultat = projection.appliquer(relation);

    assertEquals(2, resultat.size());
    assertEquals(2, resultat.get(0).size());
    assertTrue(resultat.get(0).containsKey("nom"));
    assertTrue(resultat.get(0).containsKey("age"));
    assertFalse(resultat.get(0).containsKey("id"));
  }

  @Test
  void testProjectionUneColonne() {
    List<String> colonnes = List.of("nom");
    Projection projection = new Projection(colonnes);

    List<Map<String, String>> resultat = projection.appliquer(relation);

    assertEquals(2, resultat.size());
    assertEquals(1, resultat.get(0).size());
    assertEquals("Alice", resultat.get(0).get("nom"));
  }

  @Test
  void testProjectionColonneInexistante() {
    List<String> colonnes = Arrays.asList("nom", "inexistant");
    Projection projection = new Projection(colonnes);

    List<Map<String, String>> resultat = projection.appliquer(relation);

    assertEquals(2, resultat.size());
    assertEquals(1, resultat.get(0).size()); // Seul "nom" existe
    assertFalse(resultat.get(0).containsKey("inexistant"));
  }

  @Test
  void testProjectionToutesColonnes() {
    List<String> colonnes = Arrays.asList("id", "nom", "age", "ville");
    Projection projection = new Projection(colonnes);

    List<Map<String, String>> resultat = projection.appliquer(relation);

    assertEquals(2, resultat.size());
    assertEquals(4, resultat.get(0).size());
  }

  @Test
  void testProjectionSurRelationVide() {
    List<String> colonnes = Arrays.asList("nom", "age");
    Projection projection = new Projection(colonnes);

    List<Map<String, String>> resultat = projection.appliquer(new ArrayList<>());

    assertEquals(0, resultat.size());
  }

  @Test
  void testToString() {
    List<String> colonnes = Arrays.asList("nom", "age");
    Projection projection = new Projection(colonnes);

    String str = projection.toString();
    assertTrue(str.contains("nom"));
    assertTrue(str.contains("age"));
  }
}