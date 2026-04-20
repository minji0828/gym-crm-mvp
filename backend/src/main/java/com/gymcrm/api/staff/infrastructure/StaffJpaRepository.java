package com.gymcrm.api.staff.infrastructure;

import com.gymcrm.api.staff.domain.Staff;
import com.gymcrm.api.staff.domain.StaffRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffJpaRepository extends JpaRepository<Staff, Long>, StaffRepository {
}
