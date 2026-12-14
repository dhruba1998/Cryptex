package com.cryptex;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(useMainMethod = SpringBootTest.UseMainMethod.ALWAYS)
@TestPropertySource("classpath:postgres-test.properties")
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
