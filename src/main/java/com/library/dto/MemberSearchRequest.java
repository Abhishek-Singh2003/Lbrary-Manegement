package com.library.dto;

import com.library.entity.Member.MemberStatus;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberSearchRequest {

    private String name;
    private String email;
    private MemberStatus status;
}
