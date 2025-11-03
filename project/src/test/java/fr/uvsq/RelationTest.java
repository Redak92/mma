package fr.uvsq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe Relation.
 */
class RelationTest {

  private Relation relation;
  private List<String> colonnes;
  private List<Map<String, String>> lignes;

  @BeforeEach
  void setUp() {
    colonnes = Arrays.asList("nom", "age", "salaire");

    lignes = new ArrayList<>();
    Map<String, String> ligne1 = new LinkedHashMap<>();
    ligne1.put("nom", "Alice");
    ligne1.put("age", "25");
    ligne1.put("salaire", "3000");
    lignes.add(ligne1);

    Map<String, String> ligne2 = new LinkedHashMap<>();
    ligne2.put("nom", "Bob");
    ligne2.put("age", "30");
    ligne2.put("salaire", "4000");
    lignes.add(ligne2);

    relation = new Relation(colonnes, lignes);
  }

  @Test
  void testGetColonnes() {
    assertEquals(3, relation.getColonnes().size());
    assertTrue(relation.getColonnes().contains("nom"));
    assertTrue(relation.getColonnes().contains("age"));
  }

  @Test
  void testGetLignes() {
    assertEquals(2, relation.getLignes().size());
    assertEquals("Alice", relation.getLignes().get(0).get("nom"));
  }

  @Test
  void testTaille() {
    assertEquals(2, relation.taille());
  }

  @Test
  void testProjectionColonnesValides() {
    List<String> colonnesProj = Arrays.asList("nom", "age");
    Relation resultat = relation.projection(colonnesProj);

    assertEquals(2, resultat.getColonnes().size());
    assertEquals(2, resultat.taille());
    assertEquals("Alice", resultat.getLignes().get(0).get("nom"));
    assertNull(resultat.getLignes().get(0).get("salaire"));
  }

  @Test
  void testProjectionColonneInexistante() {
    List<String> colonnesProj = Arrays.asList("nom", "inexistant");
    Relation resultat = relation.projection(colonnesProj);

    assertEquals(2, resultat.getColonnes().size());
    assertEquals(1, resultat.getLignes().get(0).size()); // Seul "nom" existe
  }

  @Test
  void testSelectionEgalite() {
    Relation resultat = relation.selection("nom", "Alice");

    assertEquals(1, resultat.taille());
    assertEquals("Alice", resultat.getLignes().get(0).get("nom"));
  }

  @Test
  void testSelectionAucunResultat() {
    Relation resultat = relation.selection("nom", "Charlie");
    assertEquals(0, resultat.taille());
  }

  @Test
  void testToString() {
    String str = relation.toString();
    assertTrue(str.contains("nom,age,salaire"));
    assertTrue(str.contains("Alice,25,3000"));
    assertTrue(str.contains("Bob,30,4000"));
  }

  @Test
  void testImmutabilite() {
    List<String> colOriginales = relation.getColonnes();
    assertThrows(UnsupportedOperationException.class, () -> {
      colOriginales.add("nouvelle");
    });
  }
}