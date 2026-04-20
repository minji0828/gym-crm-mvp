package com.gymcrm.api.staff.domain;

import java.util.List;
import java.util.Optional;

public interface StaffRepository {

    Staff save(Staff staff);

    List<Staff> findByTenantIdOrderByNameAsc(String tenantId);

    Optional<Staff> findByTenantIdAndEmail(String tenantId, String email);

    Optional<Staff> findFirstByTenantIdOrderByNameAsc(String tenantId);
}
