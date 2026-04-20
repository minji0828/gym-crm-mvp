package com.gymcrm.api.refund.presentation;

import com.gymcrm.api.refund.application.RefundCancellationResult;
import com.gymcrm.api.refund.application.RefundCancellationService;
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
@RequestMapping("/api/refund-cancellations")
public class RefundCancellationController {

    private final RefundCancellationService refundCancellationService;

    public RefundCancellationController(RefundCancellationService refundCancellationService) {
        this.refundCancellationService = refundCancellationService;
    }

    @PostMapping
    public ResponseEntity<RefundCancellationResult> create(
            @Valid @RequestBody CreateRefundCancellationRequest request
    ) {
        RefundCancellationResult created = refundCancellationService.create(request.toCommand());
        return ResponseEntity.created(URI.create("/api/refund-cancellations/" + created.id())).body(created);
    }

    @GetMapping("/member/{memberId}")
    public List<RefundCancellationResult> getByMember(@PathVariable Long memberId) {
        return refundCancellationService.getByMember(memberId);
    }
}
