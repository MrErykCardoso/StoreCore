package database;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.Statement;

public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void init() {
        try {
            String schema = new String(
                Files.readAllBytes(Paths.get("src/database/schema.sql")),
                StandardCharsets.UTF_8
            );

            try (Connection conn = ConnectionFactory.getConnection()) {
                conn.setAutoCommit(false);

                try (Statement statement = conn.createStatement()) {
                    statement.execute(schema);
                    conn.commit();
                } catch (Exception e) {
                    conn.rollback();
                    throw e;
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException(
                "Não foi possível inicializar o banco do StoreCore.", e
            );
        }
    }
}