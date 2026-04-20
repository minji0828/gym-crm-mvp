package com.gymcrm.api.checkin.domain;

import java.util.List;

public interface CheckinRepository {

    Checkin save(Checkin checkin);

    List<Checkin> findByTenantIdAndMemberIdOrderByCheckedInAtDesc(String tenantId, Long memberId);
}
