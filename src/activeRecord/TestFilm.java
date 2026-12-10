package activeRecord;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class TestFilm {

    @BeforeEach
    public void initialiser() throws SQLException, RealisateurAbsentException {

        Film.deleteTable();
        Personne.deleteTable();

        Personne.createTable();
        Film.createTable();

        Personne p1 = new Personne("Nolan", "Christopher");
        Personne p2 = new Personne("Spielberg", "Steven");

        p1.save();
        p2.save();

        Film f1 = new Film("Inception", p1);
        Film f2 = new Film("Interstellar", p1);
        Film f3 = new Film("Jurassic Park", p2);

        f1.save();
        f2.save();
        f3.save();
    }

    @AfterEach
    public void nettoyer() throws SQLException {
        Film.deleteTable();
        Personne.deleteTable();
    }

    @Test
    public void testSave() throws SQLException, RealisateurAbsentException {

        Personne p = Personne.findByName("Nolan").get(0);

        Film film = new Film("Dunkirk", p);
        film.save();

        assertNotEquals(-1, film.getId());
    }


    @Test
    public void testDelete() throws SQLException, RealisateurAbsentException {

        Personne p = Personne.findByName("Nolan").get(0);

        Film film = new Film("Dunkirk", p);
        film.save();

        film.delete();

        assertEquals(-1, film.getId());
    }


    @Test
    public void testFindByRealisateur() throws SQLException {

        Personne p = Personne.findByName("Nolan").get(0);

        ArrayList<Film> films = Film.findByRealisateur(p);

        assertEquals(2, films.size());
    }

    @Test
    public void testRealisateurAbsent() {

        Personne p = new Personne("Nolan", "Christopher");

        Film film = new Film("Inception", p);

        assertThrows(RealisateurAbsentException.class, () -> {
            film.save();
        });
    }


}
