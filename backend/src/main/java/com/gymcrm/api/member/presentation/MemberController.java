package com.gymcrm.api.member.presentation;

import com.gymcrm.api.member.application.MemberResult;
import com.gymcrm.api.member.application.MemberService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public List<MemberResult> getMembers() {
        return memberService.getAll();
    }

    @GetMapping("/{id}")
    public MemberResult getMember(@PathVariable Long id) {
        return memberService.get(id);
    }

    @PostMapping
    public ResponseEntity<MemberResult> createMember(@Valid @RequestBody CreateMemberRequest request) {
        MemberResult created = memberService.create(request.toCommand());
        return ResponseEntity.created(URI.create("/api/members/" + created.id())).body(created);
    }

    @PatchMapping("/{id}/memo")
    public MemberResult updateMemo(@PathVariable Long id, @Valid @RequestBody UpdateMemberMemoRequest request) {
        return memberService.updateMemo(request.toCommand(id));
    }
}
