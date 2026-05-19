package com.library.service;

import com.library.dto.MemberRequest;
import com.library.dto.MemberResponse;
import com.library.dto.MemberSearchRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MemberService {

    MemberResponse createMember(MemberRequest request);

    MemberResponse getMemberById(Long id);

    Page<MemberResponse> getAllMembers(Pageable pageable);

    Page<MemberResponse> searchMembers(MemberSearchRequest search, Pageable pageable);

    MemberResponse updateMember(Long id, MemberRequest request);

    MemberResponse deactivateMember(Long id);

    void deleteMember(Long id);
}
