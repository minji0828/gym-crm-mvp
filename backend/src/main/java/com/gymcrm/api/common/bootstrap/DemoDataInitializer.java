package com.gymcrm.api.common.bootstrap;

import com.gymcrm.api.gym.domain.Gym;
import com.gymcrm.api.gym.domain.GymRepository;
import com.gymcrm.api.staff.domain.Staff;
import com.gymcrm.api.staff.domain.StaffRepository;
import com.gymcrm.api.staff.domain.StaffRole;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private final GymRepository gymRepository;
    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(
            GymRepository gymRepository,
            StaffRepository staffRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.gymRepository = gymRepository;
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedGym("demo-gym", "데모짐 강남", "02-1111-1111", "서울 강남구");
        seedGym("river-fitness", "리버 피트니스", "02-2222-2222", "서울 영등포구");
        seedGym("strong-lab", "스트롱랩 성수", "02-3333-3333", "서울 성동구");

        seedStaff("demo-gym", "김대표", "manager@demo-gym.local", "demo-owner-1234", StaffRole.OWNER);
        seedStaff("demo-gym", "이데스크", "frontdesk@demo-gym.local", "demo-desk-1234", StaffRole.FRONT_DESK);
        seedStaff("river-fitness", "박매니저", "manager@river-fitness.local", "demo-manager-1234", StaffRole.MANAGER);
        seedStaff("strong-lab", "정트레이너", "trainer@strong-lab.local", "demo-trainer-1234", StaffRole.TRAINER);
    }

    private void seedGym(String tenantId, String name, String phone, String address) {
        gymRepository.findByTenantId(tenantId)
                .orElseGet(() -> gymRepository.save(new Gym(tenantId, name, phone, address)));
    }

    private void seedStaff(String tenantId, String name, String email, String rawPassword, StaffRole role) {
        staffRepository.findByTenantIdAndEmail(tenantId, email)
                .orElseGet(() -> staffRepository.save(new Staff(
                        tenantId,
                        name,
                        email,
                        passwordEncoder.encode(rawPassword),
                        role
                )));
    }
}
