package sn.isep.isepcash;

import java.io.IOException;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        ConnexionBD bd = ConnexionBD.depuisFichier("db.properties");
        GestionComptes gestion = new GestionComptes(bd);

        gestion.creerTable();
        for (String colonne : gestion.colonnes()) {
            System.out.println(colonne);
        }
    }
}