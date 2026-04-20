package com.gymcrm.api.pt.presentation;

import com.gymcrm.api.pt.application.PtPackageResult;
import com.gymcrm.api.pt.application.PtService;
import com.gymcrm.api.pt.application.PtSessionResult;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pt")
public class PtController {

    private final PtService ptService;

    public PtController(PtService ptService) {
        this.ptService = ptService;
    }

    @PostMapping("/packages")
    public ResponseEntity<PtPackageResult> createPackage(@Valid @RequestBody CreatePtPackageRequest request) {
        PtPackageResult created = ptService.createPackage(request.toCommand());
        return ResponseEntity.created(URI.create("/api/pt/packages/" + created.id())).body(created);
    }

    @GetMapping("/packages/member/{memberId}")
    public List<PtPackageResult> getPackagesByMember(@PathVariable Long memberId) {
        return ptService.getPackagesByMember(memberId);
    }

    @PostMapping("/sessions")
    public ResponseEntity<PtSessionResult> createSession(@Valid @RequestBody CreatePtSessionRequest request) {
        PtSessionResult created = ptService.createSession(request.toCommand());
        return ResponseEntity.created(URI.create("/api/pt/sessions/" + created.id())).body(created);
    }

    @GetMapping("/sessions/package/{ptPackageId}")
    public List<PtSessionResult> getSessionsByPackage(@PathVariable Long ptPackageId) {
        return ptService.getSessionsByPackage(ptPackageId);
    }

    @GetMapping("/sessions/member/{memberId}")
    public List<PtSessionResult> getSessionsByMember(@PathVariable Long memberId) {
        return ptService.getSessionsByMember(memberId);
    }
}
