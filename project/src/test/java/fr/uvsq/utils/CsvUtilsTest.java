package fr.uvsq.utils;

import fr.uvsq.Relation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe CsvUtils.
 */
class CsvUtilsTest {

  @TempDir
  Path tempDir;

  @Test
  void testLireCsvSimple() throws IOException {
    Path fichier = tempDir.resolve("test.csv");
    Files.writeString(fichier, """
        nom,age,ville
        Alice,25,Paris
        Bob,30,Lyon
        """);

    List<Map<String, String>> resultat = CsvUtils.lireCsv(fichier.toString());

    assertEquals(2, resultat.size());
    assertEquals("Alice", resultat.get(0).get("nom"));
    assertEquals("25", resultat.get(0).get("age"));
    assertEquals("Paris", resultat.get(0).get("ville"));
  }

  @Test
  void testLireCsvAvecEspaces() throws IOException {
    Path fichier = tempDir.resolve("test.csv");
    Files.writeString(fichier, """
        nom , age , ville
        Alice , 25 , Paris
        """);

    List<Map<String, String>> resultat = CsvUtils.lireCsv(fichier.toString());

    assertEquals(1, resultat.size());
    assertEquals("Alice", resultat.get(0).get("nom"));
    assertEquals("25", resultat.get(0).get("age"));
  }

  @Test
  void testLireCsvVide() throws IOException {
    Path fichier = tempDir.resolve("vide.csv");
    Files.writeString(fichier, "");

    List<Map<String, String>> resultat = CsvUtils.lireCsv(fichier.toString());

    assertEquals(0, resultat.size());
  }

  @Test
  void testLireCsvSeulementHeader() throws IOException {
    Path fichier = tempDir.resolve("header.csv");
    Files.writeString(fichier, "nom,age,ville\n");

    List<Map<String, String>> resultat = CsvUtils.lireCsv(fichier.toString());

    assertEquals(0, resultat.size());
  }

  @Test
  void testEcrireCsv() throws IOException {
    List<Map<String, String>> table = new ArrayList<>();

    Map<String, String> ligne1 = new LinkedHashMap<>();
    ligne1.put("nom", "Alice");
    ligne1.put("age", "25");
    table.add(ligne1);

    Map<String, String> ligne2 = new LinkedHashMap<>();
    ligne2.put("nom", "Bob");
    ligne2.put("age", "30");
    table.add(ligne2);

    Path fichier = tempDir.resolve("output.csv");
    CsvUtils.ecrireCsv(table, fichier.toString());

    String contenu = Files.readString(fichier);
    assertTrue(contenu.contains("nom,age"));
    assertTrue(contenu.contains("Alice,25"));
    assertTrue(contenu.contains("Bob,30"));
  }

  @Test
  void testEcrireCsvTableVide() throws IOException {
    List<Map<String, String>> table = new ArrayList<>();
    Path fichier = tempDir.resolve("vide.csv");

    CsvUtils.ecrireCsv(table, fichier.toString());

    String contenu = Files.readString(fichier);
    assertEquals("", contenu);
  }

  @Test
  void testEcrireCsvNull() {
    assertThrows(IllegalArgumentException.class, () -> {
      CsvUtils.ecrireCsv(null, "dummy.csv");
    });
  }

  @Test
  void testLireRelation() throws IOException {
    Path fichier = tempDir.resolve("relation.csv");
    Files.writeString(fichier, """
        id,nom,age
        1,Alice,25
        2,Bob,30
        """);

    Relation relation = CsvUtils.lireRelation(fichier.toString());

    assertEquals(3, relation.getColonnes().size());
    assertEquals(2, relation.taille());
    assertTrue(relation.getColonnes().contains("nom"));
  }

  @Test
  void testEcrireRelation() throws IOException {
    List<String> colonnes = Arrays.asList("nom", "age");
    List<Map<String, String>> lignes = new ArrayList<>();

    Map<String, String> ligne = new LinkedHashMap<>();
    ligne.put("nom", "Alice");
    ligne.put("age", "25");
    lignes.add(ligne);

    Relation relation = new Relation(colonnes, lignes);
    Path fichier = tempDir.resolve("relation_out.csv");

    CsvUtils.ecrireRelation(relation, fichier.toString());

    String contenu = Files.readString(fichier);
    assertTrue(contenu.contains("nom,age"));
    assertTrue(contenu.contains("Alice,25"));
  }

  @Test
  void testLireCsvColonnesManquantes() throws IOException {
    Path fichier = tempDir.resolve("manquant.csv");
    Files.writeString(fichier, """
        nom,age,ville
        Alice,25
        Bob,30,Lyon
        """);

    List<Map<String, String>> resultat = CsvUtils.lireCsv(fichier.toString());

    assertEquals(2, resultat.size());
    assertEquals("", resultat.get(0).get("ville")); // Valeur manquante = ""
  }

  @Test
  void testLireCsvLignesVides() throws IOException {
    Path fichier = tempDir.resolve("lignes_vides.csv");
    Files.writeString(fichier, """
        nom,age
        Alice,25
        
        Bob,30
        """);

    List<Map<String, String>> resultat = CsvUtils.lireCsv(fichier.toString());

    assertEquals(2, resultat.size()); // Les lignes vides sont ignorées
  }
}