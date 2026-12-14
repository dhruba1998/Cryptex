package com.cryptex;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(useMainMethod = SpringBootTest.UseMainMethod.ALWAYS, properties = {
        "spring.datasource.url=jdbc:postgresql://127.0.0.1:55433/cryptex_test",
        "spring.datasource.username=cryptex_test",
        "spring.datasource.password=synthetic-test-only"
})
class CryptexApplicationTest {

    @Test
    void startsWithFlywayAndHibernateValidation(@Autowired EntityManagerFactory factory) {
        assertThat(factory.getProperties()).containsEntry("hibernate.hbm2ddl.auto", "validate");

        try (EntityManager manager = factory.createEntityManager()) {
            Object database = manager.createNativeQuery("""
                    select current_database()
                    where to_regclass('public.flyway_schema_history') is not null
                    """).getSingleResult();
            assertThat(database).isEqualTo("cryptex_test");
        }
    }
}
