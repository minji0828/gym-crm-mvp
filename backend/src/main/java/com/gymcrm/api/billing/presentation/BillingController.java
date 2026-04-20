package com.gymcrm.api.billing.presentation;

import com.gymcrm.api.billing.application.BillingRecordResult;
import com.gymcrm.api.billing.application.BillingService;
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
@RequestMapping("/api/billing-records")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping
    public ResponseEntity<BillingRecordResult> create(@Valid @RequestBody CreateBillingRecordRequest request) {
        BillingRecordResult created = billingService.create(request.toCommand());
        return ResponseEntity.created(URI.create("/api/billing-records/" + created.id())).body(created);
    }

    @GetMapping("/member/{memberId}")
    public List<BillingRecordResult> getByMember(@PathVariable Long memberId) {
        return billingService.getByMember(memberId);
    }
}
