import activeRecord.DBConnection;
import activeRecord.Personne;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires JUnit 5 pour la classe Personne (Questions 7 et 8 du TP).
 */
public class TestPersonne {

    private Personne p1;
    private Personne p2;
    private Personne p3;
    private Personne p4;

    /**
     * Recree et peuple la table personne avant chaque test (Question 8.2).
     */
    @BeforeEach
    public void setUp() throws SQLException {
        DBConnection.setNomDB("testpersonne");

        // Supprime la table au cas ou elle existait deja, puis la recree
        Personne.deleteTable();
        Personne.createTable();

        // Peuplement de la table via la methode save()
        p1 = new Personne("Spielberg", "Steven");
        p1.save();

        p2 = new Personne("Scott", "Ridley");
        p2.save();

        p3 = new Personne("Kubrick", "Stanley");
        p3.save();

        p4 = new Personne("Fincher", "David");
        p4.save();
    }

    /**
     * Supprime toute la table personne apres chaque test (Question 8.3).
     */
    @AfterEach
    public void tearDown() throws SQLException {
        Personne.deleteTable();
    }

    /**
     * Teste la methode findAll() (Question 7.1).
     */
    @Test
    public void testFindAll() throws SQLException {
        ArrayList<Personne> liste = Personne.findAll();

        assertEquals(4, liste.size(), "La table doit contenir 4 personnes.");

        // Verification des elements
        assertEquals("Spielberg", liste.get(0).getNom());
        assertEquals("Steven", liste.get(0).getPrenom());
        assertEquals("Scott", liste.get(1).getNom());
        assertEquals("Kubrick", liste.get(2).getNom());
        assertEquals("Fincher", liste.get(3).getNom());
    }

    /**
     * Teste la methode findById() (Question 7.2).
     */
    @Test
    public void testFindById() throws SQLException {
        // Recherche d'une personne existante (p1)
        Personne trouve = Personne.findById(p1.getId());
        assertNotNull(trouve, "La personne d'id " + p1.getId() + " doit exister.");
        assertEquals("Spielberg", trouve.getNom());
        assertEquals("Steven", trouve.getPrenom());
        assertEquals(p1.getId(), trouve.getId());

        // Recherche d'un id inexistant
        Personne nonTrouve = Personne.findById(9999);
        assertNull(nonTrouve, "Une personne avec un ID inexistant doit retourner null.");
    }

    /**
     * Teste la methode findByName() (Question 7.3).
     */
    @Test
    public void testFindByName() throws SQLException {
        // Recherche d'un nom present
        ArrayList<Personne> resultat = Personne.findByName("Scott");
        assertEquals(1, resultat.size(), "Il doit y avoir une seule personne avec le nom 'Scott'.");
        assertEquals("Ridley", resultat.get(0).getPrenom());

        // Recherche avec doublon de nom
        Personne homonyme = new Personne("Scott", "Tony");
        homonyme.save();

        resultat = Personne.findByName("Scott");
        assertEquals(2, resultat.size(), "Il doit y avoir deux personnes avec le nom 'Scott'.");

        // Recherche d'un nom absent
        ArrayList<Personne> vide = Personne.findByName("Inconnu");
        assertEquals(0, vide.size(), "La recherche d'un nom absent doit retourner une liste vide.");
    }

    /**
     * Teste la sauvegarde d'une nouvelle personne (saveNew via save(), Question 8.5).
     */
    @Test
    public void testSaveNew() throws SQLException {
        Personne nouvelle = new Personne("Nolan", "Christopher");
        assertEquals(-1, nouvelle.getId(), "L'id d'une nouvelle personne non sauvegardee doit etre -1.");

        nouvelle.save();

        assertTrue(nouvelle.getId() > 0, "Apres save(), l'id doit etre mis a jour avec une valeur > 0.");

        // Verification en base
        Personne recuperee = Personne.findById(nouvelle.getId());
        assertNotNull(recuperee);
        assertEquals("Nolan", recuperee.getNom());
        assertEquals("Christopher", recuperee.getPrenom());
    }

    /**
     * Teste la mise a jour d'une personne existante (update via save(), Question 8.5).
     */
    @Test
    public void testUpdate() throws SQLException {
        int idInitial = p1.getId();
        p1.setNom("Spielberg-Modifie");
        p1.setPrenom("Steven-Junior");

        p1.save();

        assertEquals(idInitial, p1.getId(), "L'id ne doit pas changer lors d'un update.");

        // Verification en base
        Personne maj = Personne.findById(idInitial);
        assertNotNull(maj);
        assertEquals("Spielberg-Modifie", maj.getNom());
        assertEquals("Steven-Junior", maj.getPrenom());
    }

    /**
     * Teste la suppression d'une personne (delete(), Question 8.4).
     */
    @Test
    public void testDelete() throws SQLException {
        int idSupprime = p2.getId();
        p2.delete();

        // L'attribut id doit etre remis a -1
        assertEquals(-1, p2.getId(), "Apres delete(), l'attribut id doit etre remis a -1.");

        // La personne ne doit plus exister en base
        Personne absente = Personne.findById(idSupprime);
        assertNull(absente, "La personne supprimee ne doit plus etre presente en base.");

        // Verification du nombre total restant
        ArrayList<Personne> liste = Personne.findAll();
        assertEquals(3, liste.size(), "Il ne doit rester que 3 personnes apres suppression.");
    }
}
