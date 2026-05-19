package com.library.controller;

import com.library.dto.MemberRequest;
import com.library.dto.MemberResponse;
import com.library.dto.MemberSearchRequest;
import com.library.entity.Member.MemberStatus;
import com.library.response.ApiResponse;
import com.library.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/members")
@RequiredArgsConstructor
@Tag(name = "Members", description = "Member management APIs")
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    @Operation(
            summary = "Register a new member",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "name": "Alice Johnson",
                              "email": "alice@example.com",
                              "phone": "+1234567890"
                            }"""))))
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Member registered"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error or duplicate email")
    })
    public ResponseEntity<ApiResponse<MemberResponse>> createMember(@Valid @RequestBody MemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Member registered successfully", memberService.createMember(request)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get member by ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Member found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Member not found")
    })
    public ResponseEntity<ApiResponse<MemberResponse>> getMember(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(memberService.getMemberById(id)));
    }

    @GetMapping
    @Operation(summary = "Get all members (paginated)")
    public ResponseEntity<ApiResponse<Page<MemberResponse>>> getAllMembers(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")             @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field")            @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "asc or desc")           @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(ApiResponse.success(
                memberService.getAllMembers(buildPageable(page, size, sortBy, direction))));
    }

    @GetMapping("/search")
    @Operation(summary = "Search members by name, email, or status")
    public ResponseEntity<ApiResponse<Page<MemberResponse>>> searchMembers(
            @Parameter(description = "Partial name match")  @RequestParam(required = false) String name,
            @Parameter(description = "Partial email match") @RequestParam(required = false) String email,
            @Parameter(description = "Member status")       @RequestParam(required = false) MemberStatus status,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc")  String direction) {

        MemberSearchRequest search = MemberSearchRequest.builder()
                .name(name).email(email).status(status)
                .build();
        return ResponseEntity.ok(ApiResponse.success(
                memberService.searchMembers(search, buildPageable(page, size, sortBy, direction))));
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a member",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "name": "Alice Smith",
                              "email": "alice.smith@example.com",
                              "phone": "+1234567890"
                            }"""))))
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Member updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error or duplicate email"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Member not found")
    })
    public ResponseEntity<ApiResponse<MemberResponse>> updateMember(
            @PathVariable Long id, @Valid @RequestBody MemberRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Member updated successfully", memberService.updateMember(id, request)));
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate a member")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Member deactivated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Member already inactive or has active borrows"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Member not found")
    })
    public ResponseEntity<ApiResponse<MemberResponse>> deactivateMember(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Member deactivated successfully", memberService.deactivateMember(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Permanently delete a member")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Member deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Member has active borrows"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Member not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteMember(@PathVariable Long id) {
        memberService.deleteMember(id);
        return ResponseEntity.ok(ApiResponse.success("Member deleted successfully", null));
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Pageable buildPageable(int page, int size, String sortBy, String direction) {
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }
}
