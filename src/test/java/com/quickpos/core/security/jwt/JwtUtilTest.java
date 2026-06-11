package com.quickpos.core.security.jwt;

import com.quickpos.core.security.jwt.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        // Le pasamos los parámetros directamente al constructor como exige tu clase
        String testSecretKey = "MiClaveSecretaSuperSeguraDeMasDeTreintaYDosBytes123!";
        long testExpiration = 3600000L; // 1 hora

        jwtUtil = new JwtUtil(testSecretKey, testExpiration);
    }

    @Test
    void debeGenerarUnTokenValidoYExtraerElEmail() {
        // 1. Arrange (Preparar datos)
        String emailOriginal = "ingeniero@quickpos.com";

        // 2. Act (Ejecutar la acción)
        String token = jwtUtil.generateToken(emailOriginal);
        String emailExtraido = jwtUtil.extractUsername(token);        boolean esValido = jwtUtil.validateToken(token, emailOriginal);

        // 3. Assert (Verificar resultados usando AssertJ)
        assertThat(token).isNotNull().isNotEmpty();
        assertThat(emailExtraido).isEqualTo(emailOriginal);
        assertThat(esValido).isTrue();
    }

    @Test
    void debeRetornarFalsoSiElTokenSeValidaConUnEmailIncorrecto() {
        String emailCorrecto = "owner@tienda.com";
        String emailIncorrecto = "hacker@tienda.com";

        String token = jwtUtil.generateToken(emailCorrecto);
        boolean esValido = jwtUtil.validateToken(token, emailIncorrecto);

        assertThat(esValido).isFalse();
    }
}