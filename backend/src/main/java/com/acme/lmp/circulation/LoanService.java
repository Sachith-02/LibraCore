package com.acme.lmp.circulation;

import com.acme.lmp.catalog.Book;
import com.acme.lmp.catalog.BookRepository;
import com.acme.lmp.common.BusinessException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    private final BookRepository bookRepository;
    private final FineRepository fineRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private static final BigDecimal PER_DAY_FINE = new BigDecimal("1.50");

    @Transactional
    public Loan issueLoan(Long bookId, Long memberId, int days) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BusinessException("Book not found"));
        if (book.getCopiesAvailable() <= 0) {
            throw new BusinessException("No available copies");
        }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException("Member not found"));

        book.setCopiesAvailable(book.getCopiesAvailable() - 1);
        bookRepository.save(book);

        LocalDate issue = LocalDate.now();
        LocalDate due = issue.plusDays(days);

        Loan loan = Loan.builder()
                .book(book)
                .member(member)
                .issueDate(issue)
                .dueDate(due)
                .status(LoanStatus.ISSUED)
                .build();

        return loanRepository.save(loan);
    }

    @Transactional
    public Loan returnLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new BusinessException("Loan not found"));

        if (loan.getStatus() == LoanStatus.RETURNED) {
            return loan;
        }

        loan.setReturnDate(LocalDate.now());
        loan.setStatus(LoanStatus.RETURNED);

        Book book = loan.getBook();
        book.setCopiesAvailable(book.getCopiesAvailable() + 1);
        bookRepository.save(book);

        entityManager
                .createNativeQuery("CALL compute_fine(:loanId, :perDay)")
                .setParameter("loanId", loan.getId())
                .setParameter("perDay", PER_DAY_FINE)
                .executeUpdate();

        return loan;
    }

    public List<Loan> getLoansForMember(Long memberId) {
        return loanRepository.findByMemberId(memberId);
    }

    @Transactional
    public void markOverdueAndComputeFines() {
        List<Loan> overdue = loanRepository.findByStatusAndDueDateBefore(
                LoanStatus.ISSUED, LocalDate.now());

        for (Loan loan : overdue) {
            loan.setStatus(LoanStatus.OVERDUE);
            loanRepository.save(loan);

            entityManager
                    .createNativeQuery("CALL compute_fine(:loanId, :perDay)")
                    .setParameter("loanId", loan.getId())
                    .setParameter("perDay", PER_DAY_FINE)
                    .executeUpdate();
        }
    }
}
