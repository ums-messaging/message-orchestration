package com.ums.orchestration.domain.upload;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class SendRequestUploadTest {
    @Test
    void test() {

    }

    @Entity
    class SendRequestUploadEntityTest {
        @Id
        @GeneratedValue(strategy = GenerationType.SEQUENCE)
        private Long id;


    }
}