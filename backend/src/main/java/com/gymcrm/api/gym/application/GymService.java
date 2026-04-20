package com.gymcrm.api.gym.application;

import com.gymcrm.api.common.tenant.TenantProvider;
import com.gymcrm.api.gym.domain.Gym;
import com.gymcrm.api.gym.domain.GymRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GymService {

    private final GymRepository gymRepository;
    private final TenantProvider tenantProvider;

    public GymService(GymRepository gymRepository, TenantProvider tenantProvider) {
        this.gymRepository = gymRepository;
        this.tenantProvider = tenantProvider;
    }

    @Transactional
    public GymResult create(CreateGymCommand command) {
        Gym gym = new Gym(command.tenantId(), command.name(), command.phone(), command.address());
        return GymResult.from(gymRepository.save(gym));
    }

    public GymResult getCurrentGym() {
        return gymRepository.findByTenantId(tenantProvider.getCurrentTenantId())
                .map(GymResult::from)
                .orElseThrow(() -> new EntityNotFoundException("현재 tenant에 해당하는 헬스장을 찾을 수 없습니다."));
    }

    public List<GymResult> getAll() {
        return gymRepository.findAllByOrderByNameAsc().stream().map(GymResult::from).toList();
    }
}
