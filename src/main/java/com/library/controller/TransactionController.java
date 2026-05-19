package com.library.controller;

import com.library.dto.IssueRequest;
import com.library.dto.TransactionResponse;
import com.library.response.ApiResponse;
import com.library.service.TransactionService;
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
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Book issue and return transaction APIs")
public class TransactionController {

    private final TransactionService transactionService;

    // ── Issue ─────────────────────────────────────────────────────────────────

    @PostMapping("/issue")
    @Operation(
            summary = "Issue a book to a member",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "bookId": 1,
                              "memberId": 1
                            }"""))))
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Book issued successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error or member not active"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Book or member not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "No copies available or duplicate issue")
    })
    public ResponseEntity<ApiResponse<TransactionResponse>> issueBook(@Valid @RequestBody IssueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Book issued successfully", transactionService.issueBook(request)));
    }

    // ── Return ────────────────────────────────────────────────────────────────

    @PatchMapping("/{id}/return")
    @Operation(summary = "Return a borrowed book")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Book returned successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Transaction already returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Transaction not found")
    })
    public ResponseEntity<ApiResponse<TransactionResponse>> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Book returned successfully", transactionService.returnBook(id)));
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Transaction found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Transaction not found")
    })
    public ResponseEntity<ApiResponse<TransactionResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(transactionService.getById(id)));
    }

    @GetMapping
    @Operation(summary = "Get all transactions (paginated)")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getAll(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")             @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field")            @RequestParam(defaultValue = "issuedAt") String sortBy,
            @Parameter(description = "asc or desc")           @RequestParam(defaultValue = "desc") String direction) {

        return ResponseEntity.ok(ApiResponse.success(
                transactionService.getAll(buildPageable(page, size, sortBy, direction))));
    }

    @GetMapping("/member/{memberId}")
    @Operation(summary = "Get transaction history for a member")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "History retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Member not found")
    })
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getByMember(
            @PathVariable Long memberId,
            @RequestParam(defaultValue = "0")        int page,
            @RequestParam(defaultValue = "10")       int size,
            @RequestParam(defaultValue = "issuedAt") String sortBy,
            @RequestParam(defaultValue = "desc")     String direction) {

        return ResponseEntity.ok(ApiResponse.success(
                transactionService.getByMember(memberId, buildPageable(page, size, sortBy, direction))));
    }

    @GetMapping("/book/{bookId}")
    @Operation(summary = "Get transaction history for a book")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "History retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Book not found")
    })
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getByBook(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "0")        int page,
            @RequestParam(defaultValue = "10")       int size,
            @RequestParam(defaultValue = "issuedAt") String sortBy,
            @RequestParam(defaultValue = "desc")     String direction) {

        return ResponseEntity.ok(ApiResponse.success(
                transactionService.getByBook(bookId, buildPageable(page, size, sortBy, direction))));
    }

    @GetMapping("/overdue")
    @Operation(summary = "Get all overdue transactions (paginated)")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getOverdue(
            @RequestParam(defaultValue = "0")        int page,
            @RequestParam(defaultValue = "10")       int size,
            @RequestParam(defaultValue = "dueDate")  String sortBy,
            @RequestParam(defaultValue = "asc")      String direction) {

        return ResponseEntity.ok(ApiResponse.success(
                transactionService.getOverdue(buildPageable(page, size, sortBy, direction))));
    }

    @PatchMapping("/mark-overdue")
    @Operation(summary = "Mark all past-due ISSUED transactions as OVERDUE",
               description = "Scans all ISSUED transactions whose dueDate has passed and flips their status to OVERDUE in one DB update. Returns the count of affected records.")
    public ResponseEntity<ApiResponse<Integer>> markOverdue() {
        int count = transactionService.markOverdue();
        return ResponseEntity.ok(ApiResponse.success(count + " transaction(s) marked as OVERDUE", count));
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Pageable buildPageable(int page, int size, String sortBy, String direction) {
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }
}
