package com.gymcrm.api.pt.domain;

import java.util.List;
import java.util.Optional;

public interface PtPackageRepository {

    PtPackage save(PtPackage ptPackage);

    Optional<PtPackage> findByTenantIdAndId(String tenantId, Long id);

    List<PtPackage> findByTenantIdAndMemberIdOrderByCreatedAtDesc(String tenantId, Long memberId);
}
