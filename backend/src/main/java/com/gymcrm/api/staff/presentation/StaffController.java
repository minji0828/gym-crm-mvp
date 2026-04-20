package com.gymcrm.api.staff.presentation;

import com.gymcrm.api.staff.application.StaffResult;
import com.gymcrm.api.staff.application.StaffService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    public List<StaffResult> getStaffs() {
        return staffService.getAll();
    }

    @GetMapping("/current")
    public StaffResult getCurrentStaff() {
        return staffService.getCurrent();
    }

    @PostMapping
    public ResponseEntity<StaffResult> createStaff(@Valid @RequestBody CreateStaffRequest request) {
        StaffResult created = staffService.create(request.toCommand());
        return ResponseEntity.created(URI.create("/api/staff/" + created.id())).body(created);
    }
}
