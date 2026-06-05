package com.quickpos.domain.business;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusinessMemberRepository extends JpaRepository<BusinessMember, Long> {
    Optional<BusinessMember> findByPublicId(String publicId);
    Optional<BusinessMember> findByUserIdAndBusinessId(Long userId, Long businessId);
    List<BusinessMember> findByUserId(Long userId);
    List<BusinessMember> findByBusinessId(Long businessId);
}