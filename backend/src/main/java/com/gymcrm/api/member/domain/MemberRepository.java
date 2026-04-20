package com.gymcrm.api.member.domain;

import java.util.List;
import java.util.Optional;

public interface MemberRepository {

    Member save(Member member);

    Optional<Member> findByTenantIdAndId(String tenantId, Long id);

    List<Member> findAllByTenantIdOrderByCreatedAtDesc(String tenantId);
}
