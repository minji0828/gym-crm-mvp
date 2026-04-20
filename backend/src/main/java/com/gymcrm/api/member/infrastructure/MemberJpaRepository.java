package com.gymcrm.api.member.infrastructure;

import com.gymcrm.api.member.domain.Member;
import com.gymcrm.api.member.domain.MemberRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberJpaRepository extends JpaRepository<Member, Long>, MemberRepository {
}
