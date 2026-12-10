package activeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Objects;

/**
 * Patron Active Record pour la table personne.
 * Chaque instance represente un tuple de la table.
 */
public class Personne {

    private int id;
    private String nom;
    private String prenom;

    /**
     * Constructeur pour une nouvelle personne non encore enregistree dans la base (id = -1).
     *
     * @param nom le nom de famille
     * @param prenom le prenom
     */
    public Personne(String nom, String prenom) {
        this.id = -1;
        this.nom = nom;
        this.prenom = prenom;
    }

    // --- Getters et Setters ---

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return this.nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return this.prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    // --- Methodes de lecture Active Record (Question 7) ---

    /**
     * Retourne l'ensemble des tuples de la table personne sous forme d'objets.
     *
     * @return liste de toutes les personnes
     * @throws SQLException en cas d'erreur SQL
     */
    public static ArrayList<Personne> findAll() throws SQLException {
        Connection connect = DBConnection.getConnection();
        String sql = "SELECT * FROM personne;";
        PreparedStatement prep = connect.prepareStatement(sql);
        ResultSet rs = prep.executeQuery();

        ArrayList<Personne> personnes = new ArrayList<>();
        while (rs.next()) {
            Personne p = new Personne(rs.getString("nom"), rs.getString("prenom"));
            p.setId(rs.getInt("id"));
            personnes.add(p);
        }
        return personnes;
    }

    /**
     * Retourne l'objet Personne correspondant a l'id passe en parametre.
     *
     * @param id l'identifiant recherche
     * @return l'objet Personne trouve ou null s'il n'existe pas
     * @throws SQLException en cas d'erreur SQL
     */
    public static Personne findById(int id) throws SQLException {
        Connection connect = DBConnection.getConnection();
        String sql = "SELECT * FROM personne WHERE id = ?;";
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setInt(1, id);
        ResultSet rs = prep.executeQuery();

        if (rs.next()) {
            Personne p = new Personne(rs.getString("nom"), rs.getString("prenom"));
            p.setId(rs.getInt("id"));
            return p;
        }
        return null;
    }

    /**
     * Retourne la liste des personnes correspondant au nom passe en parametre.
     *
     * @param nom le nom recherche
     * @return liste des personnes ayant ce nom
     * @throws SQLException en cas d'erreur SQL
     */
    public static ArrayList<Personne> findByName(String nom) throws SQLException {
        Connection connect = DBConnection.getConnection();
        String sql = "SELECT * FROM personne WHERE nom = ?;";
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setString(1, nom);
        ResultSet rs = prep.executeQuery();

        ArrayList<Personne> personnes = new ArrayList<>();
        while (rs.next()) {
            Personne p = new Personne(rs.getString("nom"), rs.getString("prenom"));
            p.setId(rs.getInt("id"));
            personnes.add(p);
        }
        return personnes;
    }

    // --- Methodes de gestion de table (Question 8.1) ---

    /**
     * Cree la table personne dans la base courante.
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public static void createTable() throws SQLException {
        Connection connect = DBConnection.getConnection();
        String sql = "CREATE TABLE IF NOT EXISTS personne ("
                + "id INT AUTO_INCREMENT, "
                + "nom VARCHAR(40) NOT NULL, "
                + "prenom VARCHAR(40) NOT NULL, "
                + "PRIMARY KEY (id)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
        Statement stmt = connect.createStatement();
        stmt.executeUpdate(sql);
    }

    /**
     * Supprime la table personne de la base courante.
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public static void deleteTable() throws SQLException {
        Connection connect = DBConnection.getConnection();
        String sql = "DROP TABLE IF EXISTS personne;";
        Statement stmt = connect.createStatement();
        stmt.executeUpdate(sql);
    }

    // --- Methodes de persistance Active Record (Question 8.4 et 8.5) ---

    /**
     * Supprime de la base de donnees le tuple correspondant a l'objet courant.
     * L'attribut id est ensuite remis a -1.
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public void delete() throws SQLException {
        if (this.id != -1) {
            Connection connect = DBConnection.getConnection();
            String sql = "DELETE FROM personne WHERE id = ?;";
            PreparedStatement prep = connect.prepareStatement(sql);
            prep.setInt(1, this.id);
            prep.executeUpdate();
            this.id = -1;
        }
    }

    /**
     * Sauvegarde l'objet courant dans la table personne :
     * - Si id == -1 : insertion du nouveau tuple et mise a jour de id avec l'auto-increment.
     * - Si id != -1 : mise a jour des champs du tuple existant.
     *
     * @throws SQLException en cas d'erreur SQL
     */
    public void save() throws SQLException {
        if (this.id == -1) {
            this.saveNew();
        } else {
            this.update();
        }
    }

    /**
     * Insere une nouvelle personne en base et met a jour son id avec l'identifiant genere.
     */
    private void saveNew() throws SQLException {
        Connection connect = DBConnection.getConnection();
        String sql = "INSERT INTO personne (nom, prenom) VALUES (?, ?);";
        PreparedStatement prep = connect.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        prep.setString(1, this.nom);
        prep.setString(2, this.prenom);
        prep.executeUpdate();

        ResultSet rs = prep.getGeneratedKeys();
        if (rs.next()) {
            this.id = rs.getInt(1);
        }
    }

    /**
     * Met a jour les champs d'un tuple personne existant.
     */
    private void update() throws SQLException {
        Connection connect = DBConnection.getConnection();
        String sql = "UPDATE personne SET nom = ?, prenom = ? WHERE id = ?;";
        PreparedStatement prep = connect.prepareStatement(sql);
        prep.setString(1, this.nom);
        prep.setString(2, this.prenom);
        prep.setInt(3, this.id);
        prep.executeUpdate();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Personne personne = (Personne) o;
        return id == personne.id && Objects.equals(nom, personne.nom) && Objects.equals(prenom, personne.prenom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nom, prenom);
    }

    @Override
    public String toString() {
        return "(" + this.id + ") " + this.nom + ", " + this.prenom;
    }
}
