package com.quattrosalti.auth.domain.repository;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.quattrosalti.auth.domain.entity.User;
import com.quattrosalti.shared.security.UserRole;

@DataJpaTest(properties = "spring.test.database.replace=none")
@Testcontainers
public class UserRepositoryTest {

        @Container
        @ServiceConnection
        static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private TestEntityManager entityManager;

        @Test
        void shouldPersistUserAndFillDatabaseGeneratedColumns() {
                User saved = userRepository.save(new User(
                                "marco",
                                "hash",
                                UserRole.COOK));

                entityManager.flush();
                entityManager.clear();

                User reloaded = userRepository
                                .findById(saved.getId())
                                .orElseThrow();

                assertThat(reloaded.getUsername()).isEqualTo("marco");
                assertThat(reloaded.getRole()).isEqualTo(UserRole.COOK);
                assertThat(reloaded.isMustChangePassword()).isTrue();
                assertThat(reloaded.isActive()).isTrue();
                assertThat(reloaded.getCreatedAt()).isNotNull();
                assertThat(reloaded.getUpdatedAt()).isNotNull();
        }

        @Test
        void shouldRejectSecondActiveUserWithSameUsername() {
                userRepository.saveAndFlush(new User(
                                "marco",
                                "hash",
                                UserRole.COOK));

                User duplicate = new User(
                                "marco",
                                "hash2",
                                UserRole.WAITER);

                assertThatThrownBy(() -> userRepository
                                .saveAndFlush(duplicate))
                                .isInstanceOf(DataIntegrityViolationException.class)
                                .hasMessageContaining("uq_users_username_active");
        }

        @Test
        void shouldFindUserByUsername() {
                userRepository.saveAndFlush(new User(
                                "marco",
                                "hash",
                                UserRole.COOK));

                assertThat(userRepository.findByUsername("marco"))
                                .hasValueSatisfying(user -> assertThat(user
                                                .getRole())
                                                .isEqualTo(UserRole.COOK));
                assertThat(userRepository
                                .findByUsername("luca"))
                                .isEmpty();
        }

        @Test
        void shouldNotFindSoftDeletedUserByUsername() {
                User user = userRepository.saveAndFlush(new User(
                                "marco",
                                "hash",
                                UserRole.COOK));

                userRepository.delete(user);
                entityManager.flush();
                entityManager.clear();

                final String sqlString = "SELECT count(*) FROM users WHERE username = :username AND deleted_at IS NOT NULL";
                Number softDeletedRows = (Number) entityManager
                                .getEntityManager()
                                .createNativeQuery(sqlString)
                                .setParameter("username", "marco")
                                .getSingleResult();

                assertThat(softDeletedRows.longValue()).isEqualTo(1);
                assertThat(userRepository
                                .findByUsername("marco"))
                                .isEmpty();
        }

        @Test
        void shouldAllowUsernameReuseAfterSoftDelete() {
                User user = userRepository.saveAndFlush(new User(
                                "marco",
                                "hash",
                                UserRole.COOK));

                userRepository.delete(user);
                entityManager.flush();

                User replacement = userRepository.saveAndFlush(new User(
                                "marco",
                                "hash2",
                                UserRole.WAITER));

                entityManager.flush();
                entityManager.clear();

                User found = userRepository
                                .findByUsername("marco")
                                .orElseThrow();

                assertThat(found.getId()).isEqualTo(replacement.getId());
                assertThat(found.getRole()).isEqualTo(UserRole.WAITER);
        }

}
