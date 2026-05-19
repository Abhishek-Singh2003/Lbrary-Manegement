package com.library.repository;

import com.library.entity.Member;
import com.library.entity.Member.MemberStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("MemberRepository Tests")
class MemberRepositoryTest {

    @Autowired MemberRepository memberRepository;

    private Member savedMember;

    @BeforeEach
    void setUp() {
        savedMember = memberRepository.save(Member.builder()
                .name("Alice Johnson")
                .email("alice@example.com")
                .phone("+1234567890")
                .status(MemberStatus.ACTIVE)
                .build());
    }

    @Test
    @DisplayName("findByEmail should return member when email matches")
    void findByEmail_shouldReturnMember() {
        Optional<Member> result = memberRepository.findByEmail("alice@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Alice Johnson");
    }

    @Test
    @DisplayName("findByEmail should return empty when email not found")
    void findByEmail_shouldReturnEmpty_whenNotFound() {
        assertThat(memberRepository.findByEmail("unknown@example.com")).isEmpty();
    }

    @Test
    @DisplayName("existsByEmail should return true when email exists")
    void existsByEmail_shouldReturnTrue() {
        assertThat(memberRepository.existsByEmail("alice@example.com")).isTrue();
    }

    @Test
    @DisplayName("existsByEmail should return false when email not found")
    void existsByEmail_shouldReturnFalse() {
        assertThat(memberRepository.existsByEmail("nobody@example.com")).isFalse();
    }

    @Test
    @DisplayName("existsByEmailAndIdNot should return false for same member")
    void existsByEmailAndIdNot_shouldReturnFalse_forSameMember() {
        assertThat(memberRepository.existsByEmailAndIdNot("alice@example.com", savedMember.getId())).isFalse();
    }

    @Test
    @DisplayName("existsByEmailAndIdNot should return true for different member with same email")
    void existsByEmailAndIdNot_shouldReturnTrue_forDifferentMember() {
        assertThat(memberRepository.existsByEmailAndIdNot("alice@example.com", 999L)).isTrue();
    }

    @Test
    @DisplayName("updateStatus should change member status")
    void updateStatus_shouldChangeStatus() {
        memberRepository.updateStatus(savedMember.getId(), MemberStatus.INACTIVE);

        Member updated = memberRepository.findById(savedMember.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(MemberStatus.INACTIVE);
    }
}
