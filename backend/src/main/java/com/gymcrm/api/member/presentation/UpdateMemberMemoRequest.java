package com.gymcrm.api.member.presentation;

import com.gymcrm.api.member.application.UpdateMemberMemoCommand;
import jakarta.validation.constraints.Size;

public record UpdateMemberMemoRequest(
        @Size(max = 1000) String memo
) {

    public UpdateMemberMemoCommand toCommand(Long memberId) {
        return new UpdateMemberMemoCommand(memberId, memo);
    }
}
