package com.gymcrm.api.checkin.presentation;

import com.gymcrm.api.checkin.application.CheckinResult;
import com.gymcrm.api.checkin.application.CheckinService;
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
@RequestMapping("/api/checkins")
public class CheckinController {

    private final CheckinService checkinService;

    public CheckinController(CheckinService checkinService) {
        this.checkinService = checkinService;
    }

    @PostMapping
    public ResponseEntity<CheckinResult> create(@Valid @RequestBody CreateCheckinRequest request) {
        CheckinResult created = checkinService.create(request.toCommand());
        return ResponseEntity.created(URI.create("/api/checkins/" + created.id())).body(created);
    }

    @GetMapping("/member/{memberId}")
    public List<CheckinResult> getByMember(@PathVariable Long memberId) {
        return checkinService.getByMember(memberId);
    }
}
