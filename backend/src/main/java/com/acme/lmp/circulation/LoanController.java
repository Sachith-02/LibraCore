package com.acme.lmp.circulation;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public Loan create(@RequestBody IssueLoanRequest request) {
        return loanService.issueLoan(request.getBookId(), request.getMemberId(), request.getDays());
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public Loan returnLoan(@PathVariable Long id) {
        return loanService.returnLoan(id);
    }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF','MEMBER')")
    public List<Loan> getMemberLoans(@PathVariable Long memberId) {
        return loanService.getLoansForMember(memberId);
    }

    @Data
    public static class IssueLoanRequest {
        private Long bookId;
        private Long memberId;
        private int days = 14;
    }
}
