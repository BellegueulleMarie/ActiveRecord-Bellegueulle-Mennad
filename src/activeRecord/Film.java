package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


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

}
