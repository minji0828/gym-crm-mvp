package com.gymcrm.api.auth;

import com.gymcrm.api.staff.application.StaffResult;

public record LoginResponse(
        String accessToken,
        long accessTokenExpiresIn,
        String refreshToken,
        long refreshTokenExpiresIn,
        String tenantId,
        StaffResult staff
) {
}
