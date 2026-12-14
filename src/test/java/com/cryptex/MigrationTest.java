package com.cryptex;

import fixtures.Account;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.tool.schema.spi.SchemaManagementException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(useMainMethod = SpringBootTest.UseMainMethod.ALWAYS)
@TestPropertySource("classpath:postgres-test.properties")
class MigrationTest {

    @Test
    void upgradePreservesAccountsAndSatisfiesTheNewMapping(@Autowired DataSource dataSource) {
        var jdbc = new JdbcTemplate(dataSource);
        String schema = "migration_" + UUID.randomUUID().toString().replace("-", "");
        jdbc.execute("CREATE SCHEMA " + schema);
        try {
            var migrations = Flyway.configure().dataSource(dataSource)
                    .locations("classpath:db/fixture").schemas(schema);
            migrations.target("1").load().migrate();
            jdbc.update("INSERT INTO " + schema + ".fixture_account (id, email) VALUES (?, ?)",
                    1L, "alice@example.invalid");

            assertThatThrownBy(() -> validatedFactory(dataSource, schema).close())
                    .isInstanceOf(SchemaManagementException.class)
                    .hasMessageContaining("missing column [active]")
                    .hasMessageContaining("fixture_account");

            migrations.target("2").load().migrate();
            try (var factory = validatedFactory(dataSource, schema);
                    var session = factory.openSession()) {
                var account = session.find(Account.class, 1L);
                assertThat(account).isNotNull();
                assertThat(account.email).isEqualTo("alice@example.invalid");
                assertThat(account.active).isTrue();
            }
        } finally {
            jdbc.execute("DROP SCHEMA " + schema + " CASCADE");
        }
    }

    private static SessionFactory validatedFactory(DataSource dataSource, String schema) {
        var configuration = new Configuration();
        configuration.getProperties().put("hibernate.connection.datasource", dataSource);
        return configuration.addAnnotatedClass(Account.class)
                .setProperty("hibernate.default_schema", schema)
                .setProperty("hibernate.hbm2ddl.auto", "validate")
                .buildSessionFactory();
    }
}
