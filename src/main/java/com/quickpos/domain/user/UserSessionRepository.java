package com.quickpos.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findByPublicId(String publicId);
    List<UserSession> findByUserId(Long userId);
    List<UserSession> findByUserIdAndRevokedAtIsNull(Long userId);
}