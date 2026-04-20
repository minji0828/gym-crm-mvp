package com.gymcrm.api.member.application;

public record UpdateMemberMemoCommand(
        Long memberId,
        String memo
) {
}
