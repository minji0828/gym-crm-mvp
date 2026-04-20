package com.gymcrm.api.pt.domain;

import java.util.List;

public interface PtSessionRepository {

    PtSession save(PtSession ptSession);

    List<PtSession> findByTenantIdAndPtPackageIdOrderBySessionDateDescCreatedAtDesc(String tenantId, Long ptPackageId);

    List<PtSession> findByTenantIdAndPtPackageIdInOrderBySessionDateDescCreatedAtDesc(
            String tenantId,
            List<Long> ptPackageIds
    );
}
