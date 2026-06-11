package com.quickpos.domain.user;

import com.quickpos.core.security.jwt.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.generate-ddl=true",
        "spring.sql.init.mode=never", // Apaga scripts externos como schema.sql
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    // Creamos un clon falso del utilero para engañar al filtro de seguridad
    @MockBean
    private JwtUtil jwtUtil;

    @Test
    void debeGuardarYBuscarUnUsuarioPorSuPublicId() {
        // 1. Arrange (Preparar datos simulados)
        User usuario = new User();
        String publicIdOriginal = UUID.randomUUID().toString();

        // Usamos los setters de Vanilla Java que creamos
        usuario.setPublicId(publicIdOriginal);
        usuario.setFirstName("Carlos");
        usuario.setLastName("Pérez");
        usuario.setEmail("carlos@quickpos.com");
        usuario.setPasswordHash("super_secret_hash");
        usuario.setAuthProvider(User.AuthProvider.valueOf("LOCAL"));

        // Guardamos en la base de datos temporal
        userRepository.save(usuario);

        // 2. Act (Ejecutar el método personalizado que queremos probar)
        Optional<User> usuarioEncontrado = userRepository.findByPublicId(publicIdOriginal);

        // 3. Assert (Verificar que los datos coincidan perfectamente)
        assertThat(usuarioEncontrado).isPresent();
        assertThat(usuarioEncontrado.get().getEmail()).isEqualTo("carlos@quickpos.com");
        assertThat(usuarioEncontrado.get().getPublicId()).isEqualTo(publicIdOriginal);
    }

    @Test
    void debeRetornarVacioSiElPublicIdNoExiste() {
        // 1. Arrange
        String idFalso = UUID.randomUUID().toString();

        // 2. Act
        Optional<User> usuarioEncontrado = userRepository.findByPublicId(idFalso);

        // 3. Assert
        assertThat(usuarioEncontrado).isEmpty();
    }
}