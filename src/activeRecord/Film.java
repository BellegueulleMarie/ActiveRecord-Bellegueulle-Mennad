package activeRecord;

import java.sql.*;
import java.util.ArrayList;

public class Film {

    private String titre;
    private int id;
    private int id_real;

    public Film(String titre, Personne realisateur) {
        this.titre = titre;
        this.id_real = realisateur.getId();
        this.id = -1;
    }

    private Film(int id, int id_real, String titre) {
        this.id = id;
        this.id_real = id_real;
        this.titre = titre;
    }


    public static Film findById(int id) {
        try {
            Connection connection = DBConnection.getConnection();

            String sql = "SELECT * FROM film WHERE id = ?";
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int idFilm = rs.getInt("id");
                String titre = rs.getString("titre");
                int idReal = rs.getInt("id_real");

                return new Film(idFilm, idReal, titre);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public Personne getRealisateur() throws SQLException {
        return Personne.findById(this.id_real);
    }


    public static void createTable() throws SQLException {
        Connection connect = DBConnection.getConnection();

        String sql = "CREATE TABLE film (" +
                "id INT NOT NULL AUTO_INCREMENT, " +
                "titre VARCHAR(40) NOT NULL, " +
                "id_real INT, " +
                "PRIMARY KEY (id), " +
                "FOREIGN KEY (id_real) REFERENCES personne(id))";

        Statement st = connect.createStatement();
        st.executeUpdate(sql);
    }

    public static void deleteTable() throws SQLException {
        Connection connect = DBConnection.getConnection();

        String sql = "DROP TABLE IF EXISTS film";

        Statement st = connect.createStatement();
        st.executeUpdate(sql);
    }

    public void save() throws SQLException, RealisateurAbsentException {
        if (this.id_real == -1) {
            throw new RealisateurAbsentException();
        }

        if (this.id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    private void saveNew() throws SQLException {
        Connection connect = DBConnection.getConnection();

        String sql = "INSERT INTO film (titre, id_real) VALUES (?, ?)";

        PreparedStatement prep = connect.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS);

        prep.setString(1, this.titre);
        prep.setInt(2, this.id_real);

        prep.executeUpdate();

        ResultSet rs = prep.getGeneratedKeys();

        if (rs.next()) {
            this.id = rs.getInt(1);
        }
    }


    private void update() throws SQLException {
        Connection connect = DBConnection.getConnection();

        String sql = "UPDATE film SET titre = ?, id_real = ? WHERE id = ?";

        PreparedStatement prep = connect.prepareStatement(sql);

        prep.setString(1, this.titre);
        prep.setInt(2, this.id_real);
        prep.setInt(3, this.id);

        prep.executeUpdate();
    }

    public void delete() throws SQLException {
        Connection connect = DBConnection.getConnection();

        String sql = "DELETE FROM film WHERE id = ?";

        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setInt(1, this.id);

        prep.executeUpdate();

        this.id = -1;
    }


    public static ArrayList<Film> findByRealisateur(Personne p)
            throws SQLException {

        Connection connect = DBConnection.getConnection();

        String sql = "SELECT * FROM film WHERE id_real = ?";

        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setInt(1, p.getId());

        ResultSet rs = prep.executeQuery();

        ArrayList<Film> films = new ArrayList<>();

        while (rs.next()) {
            int id = rs.getInt("id");
            int idReal = rs.getInt("id_real");
            String titre = rs.getString("titre");

            Film film = new Film(id, idReal, titre);
            films.add(film);
        }

        return films;
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public int getId_real() {
        return id_real;
    }





}
