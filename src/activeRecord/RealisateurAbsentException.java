package activeRecord;

public class RealisateurAbsentException extends Exception {

    public RealisateurAbsentException() {
        super("Le réalisateur n'existe pas dans la base de données.");
    }
}