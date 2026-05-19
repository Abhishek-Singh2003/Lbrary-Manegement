package com.library.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.dto.MemberRequest;
import com.library.dto.MemberResponse;
import com.library.entity.Member.MemberStatus;
import com.library.exception.BusinessException;
import com.library.exception.GlobalExceptionHandler;
import com.library.exception.ResourceNotFoundException;
import com.library.service.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MemberController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("MemberController Tests")
class MemberControllerTest {

    @Autowired MockMvc      mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean  MemberService memberService;

    private MemberRequest  validRequest;
    private MemberResponse sampleResponse;

    @BeforeEach
    void setUp() {
        validRequest = MemberRequest.builder()
                .name("Alice Johnson")
                .email("alice@example.com")
                .phone("+1234567890")
                .build();

        sampleResponse = MemberResponse.builder()
                .id(1L).name("Alice Johnson")
                .email("alice@example.com").phone("+1234567890")
                .status(MemberStatus.ACTIVE)
                .build();
    }

    @Test
    @DisplayName("POST /members - should return 201 when member is created")
    void createMember_shouldReturn201() throws Exception {
        when(memberService.createMember(any(MemberRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("alice@example.com"));
    }

    @Test
    @DisplayName("POST /members - should return 400 when email is invalid")
    void createMember_shouldReturn400_whenEmailInvalid() throws Exception {
        validRequest.setEmail("not-an-email");

        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @DisplayName("POST /members - should return 400 when email is duplicate")
    void createMember_shouldReturn400_whenDuplicateEmail() throws Exception {
        when(memberService.createMember(any())).thenThrow(new BusinessException("Email already exists"));

        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email already exists"));
    }

    @Test
    @DisplayName("GET /members/{id} - should return 200 when found")
    void getMember_shouldReturn200() throws Exception {
        when(memberService.getMemberById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("GET /members/{id} - should return 404 when not found")
    void getMember_shouldReturn404() throws Exception {
        when(memberService.getMemberById(99L)).thenThrow(new ResourceNotFoundException("Member", 99L));

        mockMvc.perform(get("/members/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /members - should return paginated list")
    void getAllMembers_shouldReturnPage() throws Exception {
        Page<MemberResponse> page = new PageImpl<>(List.of(sampleResponse),
                PageRequest.of(0, 10), 1);
        when(memberService.getAllMembers(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/members?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    @DisplayName("PATCH /members/{id}/deactivate - should return 200")
    void deactivateMember_shouldReturn200() throws Exception {
        MemberResponse inactive = MemberResponse.builder()
                .id(1L).name("Alice Johnson").email("alice@example.com")
                .phone("+1234567890").status(MemberStatus.INACTIVE).build();
        when(memberService.deactivateMember(1L)).thenReturn(inactive);

        mockMvc.perform(patch("/members/1/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));
    }

    @Test
    @DisplayName("DELETE /members/{id} - should return 200")
    void deleteMember_shouldReturn200() throws Exception {
        doNothing().when(memberService).deleteMember(1L);

        mockMvc.perform(delete("/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
