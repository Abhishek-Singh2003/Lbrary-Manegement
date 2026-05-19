package com.library.service;

import com.library.dto.MemberRequest;
import com.library.dto.MemberResponse;
import com.library.entity.Member;
import com.library.entity.Member.MemberStatus;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.MemberMapper;
import com.library.repository.MemberRepository;
import com.library.service.impl.MemberServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MemberService Unit Tests")
class MemberServiceTest {

    @Mock MemberRepository memberRepository;
    @Mock MemberMapper     memberMapper;

    @InjectMocks MemberServiceImpl memberService;

    private Member         sampleMember;
    private MemberRequest  sampleRequest;
    private MemberResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleMember = Member.builder()
                .id(1L).name("Alice Johnson")
                .email("alice@example.com").phone("+1234567890")
                .status(MemberStatus.ACTIVE)
                .build();

        sampleRequest = MemberRequest.builder()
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

    @Nested
    @DisplayName("createMember")
    class CreateMember {

        @Test
        @DisplayName("should create member when email is unique")
        void shouldCreateMember_whenEmailIsUnique() {
            when(memberRepository.existsByEmail("alice@example.com")).thenReturn(false);
            when(memberMapper.toEntity(sampleRequest)).thenReturn(sampleMember);
            when(memberRepository.save(sampleMember)).thenReturn(sampleMember);
            when(memberMapper.toResponse(sampleMember)).thenReturn(sampleResponse);

            MemberResponse result = memberService.createMember(sampleRequest);

            assertThat(result.getEmail()).isEqualTo("alice@example.com");
            verify(memberRepository).save(sampleMember);
        }

        @Test
        @DisplayName("should normalise email to lowercase before saving")
        void shouldNormaliseEmail_toLowercase() {
            MemberRequest upperRequest = MemberRequest.builder()
                    .name("Alice").email("ALICE@EXAMPLE.COM").phone("+1234567890").build();

            when(memberRepository.existsByEmail("alice@example.com")).thenReturn(false);
            when(memberMapper.toEntity(upperRequest)).thenReturn(sampleMember);
            when(memberRepository.save(sampleMember)).thenReturn(sampleMember);
            when(memberMapper.toResponse(sampleMember)).thenReturn(sampleResponse);

            memberService.createMember(upperRequest);

            verify(sampleMember).setEmail("alice@example.com");
        }

        @Test
        @DisplayName("should throw BusinessException when email already exists")
        void shouldThrow_whenEmailAlreadyExists() {
            when(memberRepository.existsByEmail("alice@example.com")).thenReturn(true);

            assertThatThrownBy(() -> memberService.createMember(sampleRequest))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("alice@example.com");

            verify(memberRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getMemberById")
    class GetMemberById {

        @Test
        @DisplayName("should return member when found")
        void shouldReturnMember_whenFound() {
            when(memberRepository.findById(1L)).thenReturn(Optional.of(sampleMember));
            when(memberMapper.toResponse(sampleMember)).thenReturn(sampleResponse);

            MemberResponse result = memberService.getMemberById(1L);

            assertThat(result.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when not found")
        void shouldThrow_whenNotFound() {
            when(memberRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> memberService.getMemberById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Test
    @DisplayName("getAllMembers should return paginated results")
    void shouldReturnPaginatedMembers() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name"));
        Page<Member> memberPage = new PageImpl<>(List.of(sampleMember), pageable, 1);

        when(memberRepository.findAll(pageable)).thenReturn(memberPage);
        when(memberMapper.toResponse(sampleMember)).thenReturn(sampleResponse);

        Page<MemberResponse> result = memberService.getAllMembers(pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Nested
    @DisplayName("deactivateMember")
    class DeactivateMember {

        @Test
        @DisplayName("should deactivate active member with no active borrows")
        void shouldDeactivate_whenActiveAndNoBorrows() {
            when(memberRepository.findById(1L)).thenReturn(Optional.of(sampleMember));
            when(memberMapper.toResponse(sampleMember)).thenReturn(sampleResponse);

            memberService.deactivateMember(1L);

            verify(memberRepository).updateStatus(1L, MemberStatus.INACTIVE);
        }

        @Test
        @DisplayName("should throw when member is already inactive")
        void shouldThrow_whenAlreadyInactive() {
            sampleMember.setStatus(MemberStatus.INACTIVE);
            when(memberRepository.findById(1L)).thenReturn(Optional.of(sampleMember));

            assertThatThrownBy(() -> memberService.deactivateMember(1L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already inactive");
        }
    }

    @Nested
    @DisplayName("updateMember")
    class UpdateMember {

        @Test
        @DisplayName("should throw when email belongs to another member")
        void shouldThrow_whenEmailConflict() {
            when(memberRepository.findById(1L)).thenReturn(Optional.of(sampleMember));
            when(memberRepository.existsByEmailAndIdNot("alice@example.com", 1L)).thenReturn(true);

            assertThatThrownBy(() -> memberService.updateMember(1L, sampleRequest))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("already used");
        }
    }
}
