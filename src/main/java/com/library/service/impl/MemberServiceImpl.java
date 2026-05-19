package com.library.service.impl;

import com.library.dto.MemberRequest;
import com.library.dto.MemberResponse;
import com.library.dto.MemberSearchRequest;
import com.library.entity.Member;
import com.library.entity.Member.MemberStatus;
import com.library.entity.Transaction.TransactionStatus;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.MemberMapper;
import com.library.repository.MemberRepository;
import com.library.repository.MemberSpecification;
import com.library.service.MemberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final MemberMapper memberMapper;

    @Override
    @Transactional
    public MemberResponse createMember(MemberRequest request) {
        String email = request.getEmail().toLowerCase();
        if (memberRepository.existsByEmail(email)) {
            throw new BusinessException("Member with email '" + request.getEmail() + "' already exists");
        }
        Member member = memberMapper.toEntity(request);
        member.setEmail(email);
        Member saved = memberRepository.save(member);
        log.info("Member created: id={}, email={}", saved.getId(), saved.getEmail());
        return memberMapper.toResponse(saved);
    }

    @Override
    public MemberResponse getMemberById(Long id) {
        return memberMapper.toResponse(findMemberById(id));
    }

    @Override
    public Page<MemberResponse> getAllMembers(Pageable pageable) {
        return memberRepository.findAll(pageable).map(memberMapper::toResponse);
    }

    @Override
    public Page<MemberResponse> searchMembers(MemberSearchRequest search, Pageable pageable) {
        return memberRepository.findAll(MemberSpecification.withFilters(search), pageable)
                .map(memberMapper::toResponse);
    }

    @Override
    @Transactional
    public MemberResponse updateMember(Long id, MemberRequest request) {
        Member member = findMemberById(id);
        String normalizedEmail = request.getEmail().toLowerCase();

        if (memberRepository.existsByEmailAndIdNot(normalizedEmail, id)) {
            throw new BusinessException("Email '" + request.getEmail() + "' is already used by another member");
        }

        memberMapper.updateEntity(request, member);
        member.setEmail(normalizedEmail);
        Member saved = memberRepository.save(member);
        log.info("Member updated: id={}", saved.getId());
        return memberMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public MemberResponse deactivateMember(Long id) {
        Member member = findMemberById(id);

        if (member.getStatus() == MemberStatus.INACTIVE) {
            throw new BusinessException("Member is already inactive");
        }

        long activeBorrows = member.getTransactions().stream()
                .filter(t -> t.getStatus() == TransactionStatus.ISSUED)
                .count();
        if (activeBorrows > 0) {
            throw new BusinessException(
                    "Cannot deactivate member with " + activeBorrows + " active borrow(s). Return all books first");
        }

        memberRepository.updateStatus(id, MemberStatus.INACTIVE);
        member.setStatus(MemberStatus.INACTIVE);
        log.info("Member deactivated: id={}", id);
        return memberMapper.toResponse(member);
    }

    @Override
    @Transactional
    public void deleteMember(Long id) {
        Member member = findMemberById(id);

        long activeBorrows = member.getTransactions().stream()
                .filter(t -> t.getStatus() == TransactionStatus.ISSUED)
                .count();
        if (activeBorrows > 0) {
            throw new BusinessException(
                    "Cannot delete member with " + activeBorrows + " active borrow(s). Return all books first");
        }

        memberRepository.delete(member);
        log.info("Member deleted: id={}", id);
    }

    private Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member", id));
    }
}
