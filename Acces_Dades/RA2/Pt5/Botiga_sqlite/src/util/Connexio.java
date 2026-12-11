package util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Connexio {
    private static final String URL = "jdbc:sqlite:botiga.db";

    public static Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection(URL);
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }
        return con;
    }

    public static void crearTaules() throws SQLException, IOException {
        try (
            Connection con = getConnection();
            Statement st = con.createStatement()) {
            st.executeUpdate(Files.readString(Path.of("sql/schema.sql")));
        }
    }
}