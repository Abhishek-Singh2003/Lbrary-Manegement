# Git Commit Messages

Conventional Commits format: `<type>(<scope>): <subject>`

---

## Initial Setup

```
feat(init): scaffold Spring Boot 3.2 project with Maven

- Add pom.xml with Web, JPA, Validation, Flyway, Lombok, MapStruct, Swagger
- Configure application.yml with dev/prod profiles
- Add BaseEntity with JPA auditing (createdAt, updatedAt)
- Bootstrap LibraryManagementApplication with @EnableJpaAuditing
- Add ApiResponse<T> wrapper for uniform JSON responses
- Configure OpenAPI/Swagger with springdoc-openapi
```

---

## Book Module

```
feat(books): implement complete Book management module

- Add Book entity with soft-delete (@SQLRestriction), BookCategory enum
- Add BookRequest DTO with @ValidBookCopies cross-field validation
- Add BookResponse DTO with all fields including shelfLocation
- Add BookMapper (MapStruct) for entity↔DTO conversion
- Add BookRepository with JpaSpecificationExecutor and softDeleteById
- Add BookSpecification for dynamic title/author/isbn/category filtering
- Add BookService interface and BookServiceImpl with full CRUD
- Add BookController with pagination, sorting, search endpoints
- Add V3__book_add_columns.sql Flyway migration
```

---

## Member Module

```
feat(members): implement complete Member management module

- Add Member entity with MemberStatus enum (ACTIVE/INACTIVE/SUSPENDED/EXPIRED)
- Add MemberRequest DTO with email, name, phone validation
- Add MemberResponse DTO
- Add MemberMapper (MapStruct)
- Add MemberRepository with JpaSpecificationExecutor and updateStatus
- Add MemberSpecification for dynamic name/email/status filtering
- Add MemberService interface and MemberServiceImpl
- Add deactivateMember with active-borrow guard
- Add MemberController with pagination, sorting, search, deactivate endpoints
- Add V4__member_add_inactive_status.sql Flyway migration
```

---

## Transaction Module

```
feat(transactions): implement Issue/Return transaction module

- Add Transaction entity with TransactionStatus enum (ISSUED/RETURNED/OVERDUE)
- Add IssueRequest DTO and TransactionResponse DTO
- Add TransactionMapper (MapStruct)
- Add TransactionRepository with bulk markOverdueTransactions JPQL update
- Add TransactionService interface and TransactionServiceImpl
- Add issueBook with member-active, availability, duplicate-issue guards
- Add returnBook with already-returned guard
- Add getByMember, getByBook, getOverdue, markOverdue operations
- Add BookNotAvailableException, DuplicateTransactionException, InvalidTransactionStateException
- Add V5__create_transactions_table.sql Flyway migration
- Configure loan-period-days via application.yml
```

---

## Frontend Integration

```
feat(frontend): add Angular 17 frontend with Bootstrap 5

- Scaffold standalone Angular app with lazy-loaded feature routes
- Add core models mirroring backend DTOs (Book, Member, Transaction)
- Add BookService, MemberService, TransactionService with HttpClient
- Add httpInterceptor for global loading spinner and error toasts
- Add ToastService and LoadingService using Angular Signals
- Add Dashboard with stat cards and recent transactions (forkJoin)
- Add BookList with debounced search, sort, pagination, soft-delete
- Add BookForm with Reactive Forms and cross-field validation
- Add MemberList with search, deactivate, delete confirmation modal
- Add MemberForm with Reactive Forms
- Add IssueBook with live typeahead search for books and members
- Add ReturnBook with transaction lookup and confirmation
- Add TransactionHistory with filter modes and mark-overdue action
- Add shared PaginationComponent, ToastComponent, SpinnerComponent, ConfirmModalComponent
- Configure proxy.conf.json for dev API proxy to localhost:8080
```

---

## Production Enhancements

```
feat(prod): add production-ready enhancements

- Add Spring Boot Actuator with health, info, metrics endpoints
- Add CORS configuration via WebConfig with profile-aware allowed origins
- Add RequestLoggingFilter with correlation ID for request traceability
- Add structured logging with file appender and pattern layout
- Add dev/prod profile separation in application.yml
- Add HikariCP connection pool tuning
- Add server compression for JSON responses
- Fix BookMapper and MemberMapper to reference transactions (not borrowRecords)
- Fix BookServiceImpl and MemberServiceImpl to use TransactionStatus
```

---

## Testing

```
test: add unit, controller, and repository test suites

- Add BookServiceTest with Mockito covering create/read/update/delete
- Add MemberServiceTest covering create, deactivate, email-conflict cases
- Add TransactionServiceTest covering issue, return, markOverdue
- Add BookControllerTest with MockMvc covering all endpoints and error cases
- Add MemberControllerTest with MockMvc covering all endpoints
- Add TransactionControllerTest with MockMvc covering issue/return/overdue
- Add BookRepositoryTest with @DataJpaTest covering soft-delete and ISBN queries
- Add MemberRepositoryTest covering email uniqueness and status update
- Add TransactionRepositoryTest covering markOverdue bulk update
- Add application-test.yml with H2 in-memory database for slice tests
```

---

## Docker & DevOps

```
chore(docker): add Docker and docker-compose support

- Add multi-stage Dockerfile (builder + runtime) with non-root user
- Add docker-compose.yml with mysql, backend, frontend services
- Add MySQL healthcheck and backend depends_on condition
- Add named volumes for mysql_data and logs
- Add .gitignore covering Maven, IDE, Node, logs, secrets
```

---

## Final Cleanup

```
chore(cleanup): final review and production submission prep

- Add professional README.md with architecture, setup, and API docs
- Remove deprecated BorrowRecord, BorrowService, BorrowController stubs
- Ensure all @Slf4j log statements use structured placeholders
- Validate all Flyway migrations run in sequence without conflicts
- Add COMMIT_MESSAGES.md with conventional commit history
```
