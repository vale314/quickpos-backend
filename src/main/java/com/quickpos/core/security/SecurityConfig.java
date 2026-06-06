package com.quickpos.core.security;

import com.quickpos.core.security.jwt.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    // Constructor explícito para inyección de dependencias (Vanilla Java)
    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthFilter,
            AuthenticationProvider authenticationProvider) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.authenticationProvider = authenticationProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Apagamos CSRF porque los tokens JWT ya nos protegen contra esto (arquitectura REST)
                .csrf(csrf -> csrf.disable())

                // 2. Configuramos los permisos de las rutas HTTP
                .authorizeHttpRequests(auth -> auth
                        // Dejamos la puerta abierta SOLO para iniciar sesión o registrarse
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        // Cualquier otra ruta en toda la aplicación exigirá un token válido
                        .anyRequest().authenticated()
                )

                // 3. Le decimos a Spring que NO guarde sesiones en la memoria del servidor (STATELESS)
                // Cada petición es independiente y debe traer su propio token
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 4. Le indicamos quién es el encargado de ir a buscar a los usuarios a la Base de Datos
                .authenticationProvider(authenticationProvider)

                // 5. ¡El toque mágico! Ponemos a nuestro "cadenero" (Filtro JWT) en la puerta principal,
                // justo antes del filtro tradicional de usuario/contraseña de Spring
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}