package com.quickpos.domain.auth;

import com.quickpos.core.security.jwt.JwtUtil;
import com.quickpos.domain.auth.dto.AuthResponse;
import com.quickpos.domain.auth.dto.LoginRequest;
import com.quickpos.domain.auth.dto.RegisterRequest;
import com.quickpos.domain.business.Business;
import com.quickpos.domain.business.BusinessMember;
import com.quickpos.domain.business.BusinessMemberRepository;
import com.quickpos.domain.business.BusinessRepository;
import com.quickpos.domain.user.User;
import com.quickpos.domain.user.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final BusinessMemberRepository businessMemberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    // Constructor explícito (Vanilla Java)
    public AuthService(UserRepository userRepository,
                       BusinessRepository businessRepository,
                       BusinessMemberRepository businessMemberRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.businessRepository = businessRepository;
        this.businessMemberRepository = businessMemberRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 1. Validar si el email ya existe
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        // 2. Crear la entidad User y llenar TODOS los campos obligatorios
        User user = new User();
        user.setPublicId(UUID.randomUUID().toString());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        // Asignaciones obligatorias (evitan el PropertyValueException)
        user.setAuthProvider(User.AuthProvider.LOCAL);
        user.setEmailVerified(false); // Valor por defecto inicial
        user.setStatus(User.UserStatus.valueOf("ACTIVE"));     // Valor por defecto inicial
        user.setTokenVersion(1);      // Valor por defecto inicial
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        // 3. Guardar en la BD (ahora el objeto está completo y no fallará)
        // Sobrescribimos la variable user para obtener el ID real generado por MySQL
        user = userRepository.save(user);

        // 4. Crear y guardar el Business
        Business business = new Business();
        business.setName(request.businessName());
        business.setCreatedBy(user);
        business.setCurrentPlan(Business.BusinessPlan.FREE);
        business.setStatus(Business.BusinessStatus.ACTIVE);

        business = businessRepository.save(business);

        // 5. Crear el "Pegamento": BusinessMember (Rol OWNER)
        BusinessMember member = new BusinessMember();
        member.setUser(user);
        member.setBusiness(business);
        member.setRole(BusinessMember.MemberRole.OWNER);
        member.setStatus(BusinessMember.MemberStatus.ACTIVE);

        businessMemberRepository.save(member);

        // 6. Generar su token de acceso
        String token = jwtUtil.generateToken(user.getEmail());

        return new AuthResponse(token, user.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        // 1. El AuthenticationManager verifica la contraseña contra la BD automáticamente
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        // 2. Si la línea anterior no lanza error, las credenciales son correctas. Buscamos al usuario.
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        // 3. Generamos su token de acceso
        String token = jwtUtil.generateToken(user.getEmail());

        return new AuthResponse(token, user.getEmail());
    }
}