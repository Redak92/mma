package fr.uvsq.operateurs;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe Jointure.
 */
class JointureTest {

  private List<Map<String, String>> relationGauche;
  private List<Map<String, String>> relationDroite;

  @BeforeEach
  void setUp() {
    // Relation gauche: users (id, nom)
    relationGauche = new ArrayList<>();

    Map<String, String> user1 = new LinkedHashMap<>();
    user1.put("id", "1");
    user1.put("nom", "Alice");
    relationGauche.add(user1);

    Map<String, String> user2 = new LinkedHashMap<>();
    user2.put("id", "2");
    user2.put("nom", "Bob");
    relationGauche.add(user2);

    Map<String, String> user3 = new LinkedHashMap<>();
    user3.put("id", "3");
    user3.put("nom", "Charlie");
    relationGauche.add(user3);

    // Relation droite: orders (user_id, montant)
    relationDroite = new ArrayList<>();

    Map<String, String> order1 = new LinkedHashMap<>();
    order1.put("user_id", "1");
    order1.put("montant", "100");
    relationDroite.add(order1);

    Map<String, String> order2 = new LinkedHashMap<>();
    order2.put("user_id", "1");
    order2.put("montant", "200");
    relationDroite.add(order2);

    Map<String, String> order3 = new LinkedHashMap<>();
    order3.put("user_id", "2");
    order3.put("montant", "150");
    relationDroite.add(order3);
  }

  @Test
  void testJointureSimple() {
    Jointure jointure = new Jointure("id", "user_id");
    List<Map<String, String>> resultat = jointure.appliquer(relationGauche, relationDroite);

    assertEquals(3, resultat.size());
  }

  @Test
  void testJointureContenuCorrect() {
    Jointure jointure = new Jointure("id", "user_id");
    List<Map<String, String>> resultat = jointure.appliquer(relationGauche, relationDroite);

    // Alice a 2 commandes
    long aliceCommandes = resultat.stream()
        .filter(l -> l.get("nom").equals("Alice"))
        .count();
    assertEquals(2, aliceCommandes);

    // Bob a 1 commande
    long bobCommandes = resultat.stream()
        .filter(l -> l.get("nom").equals("Bob"))
        .count();
    assertEquals(1, bobCommandes);

    // Charlie n'a pas de commande
    long charlieCommandes = resultat.stream()
        .filter(l -> l.get("nom").equals("Charlie"))
        .count();
    assertEquals(0, charlieCommandes);
  }

  @Test
  void testJointureColonnesMergees() {
    Jointure jointure = new Jointure("id", "user_id");
    List<Map<String, String>> resultat = jointure.appliquer(relationGauche, relationDroite);

    Map<String, String> premiereLigne = resultat.get(0);
    assertTrue(premiereLigne.containsKey("id"));
    assertTrue(premiereLigne.containsKey("nom"));
    assertTrue(premiereLigne.containsKey("user_id") || premiereLigne.containsKey("R2_user_id"));
    assertTrue(premiereLigne.containsKey("montant"));
  }

  @Test
  void testJointureMemesNoms() {
    // Cas où les deux colonnes ont le même nom
    Jointure jointure = new Jointure("id", "id");

    List<Map<String, String>> gauche = new ArrayList<>();
    Map<String, String> g1 = new LinkedHashMap<>();
    g1.put("id", "1");
    g1.put("valeur", "A");
    gauche.add(g1);

    List<Map<String, String>> droite = new ArrayList<>();
    Map<String, String> d1 = new LinkedHashMap<>();
    d1.put("id", "1");
    d1.put("info", "X");
    droite.add(d1);

    List<Map<String, String>> resultat = jointure.appliquer(gauche, droite);

    assertEquals(1, resultat.size());
    assertTrue(resultat.get(0).containsKey("R2_id"));
  }

  @Test
  void testJointureAucuneCorrespondance() {
    Jointure jointure = new Jointure("id", "user_id");

    List<Map<String, String>> droite = new ArrayList<>();
    Map<String, String> order = new LinkedHashMap<>();
    order.put("user_id", "999");
    order.put("montant", "500");
    droite.add(order);

    List<Map<String, String>> resultat = jointure.appliquer(relationGauche, droite);

    assertEquals(0, resultat.size());
  }

  @Test
  void testJointureRelationVide() {
    Jointure jointure = new Jointure("id", "user_id");
    List<Map<String, String>> resultat = jointure.appliquer(
        new ArrayList<>(),
        relationDroite
    );

    assertEquals(0, resultat.size());
  }

  @Test
  void testJointureColonneInexistante() {
    Jointure jointure = new Jointure("inexistant", "user_id");
    List<Map<String, String>> resultat = jointure.appliquer(relationGauche, relationDroite);

    assertEquals(0, resultat.size());
  }

  @Test
  void testToString() {
    Jointure jointure = new Jointure("id", "user_id");
    String str = jointure.toString();

    assertTrue(str.contains("id"));
    assertTrue(str.contains("user_id"));
  }
}