package com.gymcrm.api.pt.infrastructure;

import com.gymcrm.api.pt.domain.PtPackage;
import com.gymcrm.api.pt.domain.PtPackageRepository;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PtPackageJpaRepository extends JpaRepository<PtPackage, Long>, PtPackageRepository {
}
