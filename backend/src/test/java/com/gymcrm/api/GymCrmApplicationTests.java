package com.gymcrm.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class GymCrmApplicationTests {

    private static final String DEMO_TENANT = "demo-gym";
    private static final String OWNER_EMAIL = "manager@demo-gym.local";
    private static final String OWNER_PASSWORD = "demo-owner-1234";
    private static final String FRONT_DESK_EMAIL = "frontdesk@demo-gym.local";
    private static final String FRONT_DESK_PASSWORD = "demo-desk-1234";
    private static final String RIVER_MANAGER_EMAIL = "manager@river-fitness.local";
    private static final String RIVER_MANAGER_PASSWORD = "demo-manager-1234";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    void loginReturnsJwtToken() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "email": "%s",
                                  "password": "%s"
                                }
                                """.formatted(DEMO_TENANT, OWNER_EMAIL, OWNER_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.accessTokenExpiresIn").value(1800))
                .andExpect(jsonPath("$.refreshTokenExpiresIn").value(86400))
                .andExpect(jsonPath("$.tenantId").value(DEMO_TENANT))
                .andExpect(jsonPath("$.staff.email").value(OWNER_EMAIL));
    }

    @Test
    void refreshReturnsNewTokenPair() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "email": "%s",
                                  "password": "%s"
                                }
                                """.formatted(DEMO_TENANT, OWNER_EMAIL, OWNER_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();

        String refreshToken = readJsonField(loginResult, "refreshToken");

        MvcResult refreshResult = mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.staff.email").value(OWNER_EMAIL))
                .andReturn();

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshToken)))
                .andExpect(status().isBadRequest());

        String rotatedRefreshToken = readJsonField(refreshResult, "refreshToken");
        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(rotatedRefreshToken)))
                .andExpect(status().isOk());
    }

    @Test
    void logoutRevokesRefreshToken() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "email": "%s",
                                  "password": "%s"
                                }
                                """.formatted(DEMO_TENANT, OWNER_EMAIL, OWNER_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();

        String refreshToken = readJsonField(loginResult, "refreshToken");

        mockMvc.perform(post("/api/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshToken)))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshToken)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unauthenticatedMutatingRequestIsRejected() throws Exception {
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "인증 없는 회원",
                                  "phone": "010-2222-3333",
                                  "emergencyContact": "010-9999-0000",
                                  "membershipPlan": "1개월 회원권",
                                  "membershipStatus": "ACTIVE",
                                  "membershipStartDate": "%s",
                                  "membershipEndDate": "%s",
                                  "memo": "실패해야 함"
                                }
                                """.formatted(LocalDate.now(), LocalDate.now().plusMonths(1))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void currentStaffUsesJwtClaims() throws Exception {
        String token = login("river-fitness", RIVER_MANAGER_EMAIL, RIVER_MANAGER_PASSWORD);

        mockMvc.perform(get("/api/staff/current")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(RIVER_MANAGER_EMAIL))
                .andExpect(jsonPath("$.role").value("MANAGER"));
    }

    @Test
    void cannotCreateDuplicateStaffWithinSameTenant() throws Exception {
        String ownerToken = login(DEMO_TENANT, OWNER_EMAIL, OWNER_PASSWORD);
        String duplicateEmail = "duplicate-" + System.nanoTime() + "@demo-gym.local";

        mockMvc.perform(post("/api/staff")
                        .header(HttpHeaders.AUTHORIZATION, bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "첫 직원",
                                  "email": "%s",
                                  "password": "trainer-pass-1234",
                                  "role": "TRAINER"
                                }
                                """.formatted(duplicateEmail)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/staff")
                        .header(HttpHeaders.AUTHORIZATION, bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "중복 직원",
                                  "email": "%s",
                                  "password": "trainer-pass-1234",
                                  "role": "TRAINER"
                                }
                                """.formatted(duplicateEmail)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("같은 헬스장에 이미 등록된 staff 이메일입니다."));
    }

    @Test
    void frontDeskCannotCreatePtPackage() throws Exception {
        String frontDeskToken = login(DEMO_TENANT, FRONT_DESK_EMAIL, FRONT_DESK_PASSWORD);
        long memberId = createMember(frontDeskToken);

        mockMvc.perform(post("/api/pt/packages")
                        .header(HttpHeaders.AUTHORIZATION, bearer(frontDeskToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "memberId": %d,
                                  "trainerName": "정트레이너",
                                  "totalSessions": 10,
                                  "remainingSessions": 10,
                                  "expiresAt": "%s"
                                }
                                """.formatted(memberId, LocalDate.now().plusMonths(1))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("현재 역할에서는 이 작업을 수행할 수 없습니다."));
    }

    @Test
    void trainerCannotCreateBillingRecord() throws Exception {
        String trainerEmail = createDemoGymTrainer();
        String trainerToken = login(DEMO_TENANT, trainerEmail, "trainer-pass-1234");
        String frontDeskToken = login(DEMO_TENANT, FRONT_DESK_EMAIL, FRONT_DESK_PASSWORD);
        long memberId = createMember(frontDeskToken);

        mockMvc.perform(post("/api/billing-records")
                        .header(HttpHeaders.AUTHORIZATION, bearer(trainerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "memberId": %d,
                                  "amount": %s,
                                  "status": "PAID",
                                  "dueDate": "%s",
                                  "updatedBy": "%s"
                                }
                                """.formatted(memberId, BigDecimal.valueOf(99000), LocalDate.now().plusDays(3), trainerEmail)))
                .andExpect(status().isForbidden());
    }

    @Test
    void trainerCanUpdateMemberMemo() throws Exception {
        String trainerEmail = createDemoGymTrainer();
        String trainerToken = login(DEMO_TENANT, trainerEmail, "trainer-pass-1234");
        String frontDeskToken = login(DEMO_TENANT, FRONT_DESK_EMAIL, FRONT_DESK_PASSWORD);
        long memberId = createMember(frontDeskToken);

        mockMvc.perform(patch("/api/members/{id}/memo", memberId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(trainerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "memo": "트레이너 후속 메모"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.memo").value("트레이너 후속 메모"));
    }

    @Test
    void getPtSessionsByMemberReturnsCreatedSession() throws Exception {
        String ownerToken = login(DEMO_TENANT, OWNER_EMAIL, OWNER_PASSWORD);
        String trainerEmail = createDemoGymTrainer();
        String trainerToken = login(DEMO_TENANT, trainerEmail, "trainer-pass-1234");
        String frontDeskToken = login(DEMO_TENANT, FRONT_DESK_EMAIL, FRONT_DESK_PASSWORD);
        long memberId = createMember(frontDeskToken);
        long ptPackageId = createPtPackage(memberId, ownerToken);
        createPtSession(ptPackageId, trainerEmail, trainerToken);

        mockMvc.perform(get("/api/pt/sessions/member/{memberId}", memberId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(trainerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ptPackageId").value(ptPackageId))
                .andExpect(jsonPath("$[0].handledBy").value(trainerEmail));
    }

    private String login(String tenantId, String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tenantId": "%s",
                                  "email": "%s",
                                  "password": "%s"
                                }
                                """.formatted(tenantId, email, password)))
                .andExpect(status().isOk())
                .andReturn();

        Matcher matcher = Pattern.compile("\"accessToken\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new IllegalStateException("응답에서 accessToken을 찾을 수 없습니다.");
        }
        return matcher.group(1);
    }

    private String readJsonField(MvcResult result, String fieldName) throws Exception {
        Matcher matcher = Pattern.compile("\"%s\"\\s*:\\s*\"([^\"]+)\"".formatted(fieldName))
                .matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new IllegalStateException("응답에서 %s 값을 찾을 수 없습니다.".formatted(fieldName));
        }
        return matcher.group(1);
    }

    private long createMember(String token) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/members")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "테스트 회원 %s",
                                  "phone": "010-1234-5678",
                                  "emergencyContact": "010-9999-0000",
                                  "membershipPlan": "1개월 회원권",
                                  "membershipStatus": "ACTIVE",
                                  "membershipStartDate": "%s",
                                  "membershipEndDate": "%s",
                                  "memo": "초기 상담"
                                }
                                """.formatted(System.nanoTime(), LocalDate.now(), LocalDate.now().plusMonths(1))))
                .andExpect(status().isCreated())
                .andReturn();

        return readId(result);
    }

    private long createPtPackage(long memberId, String ownerToken) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/pt/packages")
                        .header(HttpHeaders.AUTHORIZATION, bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "memberId": %d,
                                  "trainerName": "정트레이너",
                                  "totalSessions": 10,
                                  "remainingSessions": 10,
                                  "expiresAt": "%s"
                                }
                                """.formatted(memberId, LocalDate.now().plusMonths(1))))
                .andExpect(status().isCreated())
                .andReturn();

        return readId(result);
    }

    private void createPtSession(long ptPackageId, String trainerEmail, String trainerToken) throws Exception {
        mockMvc.perform(post("/api/pt/sessions")
                        .header(HttpHeaders.AUTHORIZATION, bearer(trainerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ptPackageId": %d,
                                  "sessionDate": "%s",
                                  "note": "하체 루틴",
                                  "handledBy": "%s"
                                }
                                """.formatted(ptPackageId, LocalDate.now(), trainerEmail)))
                .andExpect(status().isCreated());
    }

    private long readId(MvcResult result) throws Exception {
        Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(result.getResponse().getContentAsString());
        if (!matcher.find()) {
            throw new IllegalStateException("응답에서 id를 찾을 수 없습니다: " + result.getResponse().getContentAsString());
        }
        return Long.parseLong(matcher.group(1));
    }

    private String createDemoGymTrainer() throws Exception {
        String ownerToken = login(DEMO_TENANT, OWNER_EMAIL, OWNER_PASSWORD);
        String trainerEmail = "trainer-" + System.nanoTime() + "@demo-gym.local";
        mockMvc.perform(post("/api/staff")
                        .header(HttpHeaders.AUTHORIZATION, bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "데모 트레이너",
                                  "email": "%s",
                                  "password": "trainer-pass-1234",
                                  "role": "TRAINER"
                                }
                                """.formatted(trainerEmail)))
                .andExpect(status().isCreated());
        return trainerEmail;
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
