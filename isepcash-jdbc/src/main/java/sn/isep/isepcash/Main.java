package sn.isep.isepcash;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        ConnexionBD bd = ConnexionBD.depuisFichier("db.properties");
        GestionComptes gestion = new GestionComptes(bd);

        gestion.creerTable();
        for (String colonne : gestion.colonnes()) {
            System.out.println(colonne);
        }

        System.out.println(gestion.ajouter(new Compte("771234567", "Awa Diop", "STD", 200000)));
        System.out.println(gestion.ajouter(new Compte("781112233", "Moussa Fall", "PRM", 300000)));
        System.out.println(gestion.ajouter(new Compte("701234500", "Fatou Sarr", "MAR", 15000)));
        System.out.println(gestion.ajouter(new Compte("761010101", "Ibrahima Ndiaye", "STD", 0)));
        System.out.println(gestion.ajouter(new Compte("751112222", "Khady Ba", "PRM", 0)));
       System.out.println(gestion.ajouter(new Compte("771234567", "Doublon", "STD", 0)));
        //System.out.println(gestion.ajouter(new Compte("770000001", "Ndeye N'Diaye", "STD", 0)));
                for (Compte c : gestion.lister()) {
            System.out.println(c);
        }
        System.out.println("Recherche 781112233 : " + gestion.trouver("781112233"));
        System.out.println("Recherche 700000000 : " + gestion.trouver("700000000"));
               System.out.println("Comptes STD :");
        for (Compte c : gestion.listerParType("STD")) {
            System.out.println(c);
        }
        System.out.println("Solde >= 100000 :");
        for (Compte c : gestion.soldeAuMoins(100000)) {
            System.out.println(c);
        }
        for (Map.Entry<String, long[]> e : gestion.statistiquesParType().entrySet()) {
            System.out.println(e.getKey() + " : " + e.getValue()[0]
                    + " compte(s), " + e.getValue()[1] + " FCFA");
        }
                System.out.println("Depot sur 761010101 : " + gestion.deposer("761010101", 50000) + " ligne(s)");
        System.out.println("Depot sur 700000000 : " + gestion.deposer("700000000", 50000) + " ligne(s)");
        System.out.println("Nouveau titulaire : " + gestion.changerTitulaire("701234500", "Fatou Sarr Diallo") + " ligne(s)");
        System.out.println("Bonus PRM : " + gestion.bonusParType("PRM", 1000) + " ligne(s)");
        for (Compte c : gestion.lister()) {
            System.out.println(c);
        } 
    
            System.out.println("Suppression 751112222 : " + gestion.supprimer("751112222") + " ligne(s)");
        System.out.println("Suppression 751112222 : " + gestion.supprimer("751112222") + " ligne(s)");
        gestion.deposer("701234500", -15000);
        System.out.println("Soldes nuls supprimes : " + gestion.supprimerSoldesNuls());
        for (Compte c : gestion.lister()) {
            System.out.println(c);
        }
                gestion.ajouterColonne("email VARCHAR(100)");
        gestion.ajouterColonne("ville VARCHAR(40) NOT NULL DEFAULT 'Dakar'");
        gestion.modifierColonne("titulaire VARCHAR(120) NOT NULL");
                gestion.renommerColonne("email", "courriel");
        for (String colonne : gestion.colonnes()) {
            System.out.println(colonne);
        }
                try (Connection cx = bd.ouvrir();
             Statement st = cx.createStatement()) {
            st.executeUpdate("UPDATE compte SET courriel = 'awa.diop@isep.sn', ville = 'Thies' "
                    + "WHERE numero = '771234567'");
            try (ResultSet rs = st.executeQuery(
                    "SELECT numero, titulaire, ville, courriel FROM compte ORDER BY numero")) {
                while (rs.next()) {
                    System.out.println(rs.getString("numero") + " " + rs.getString("titulaire")
                            + " " + rs.getString("ville") + " " + rs.getString("courriel"));
                }
            }
        }

        gestion.supprimerColonne("courriel");
        System.out.println("Apres DROP COLUMN :");
        for (String colonne : gestion.colonnes()) {
            System.out.println(colonne);
        }
        for (Compte c : gestion.lister()) {
            System.out.println(c);
        }
                
}
}