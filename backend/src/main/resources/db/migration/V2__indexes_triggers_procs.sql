CREATE INDEX idx_books_title ON books(title);
CREATE INDEX idx_books_author ON books(author);
CREATE INDEX idx_loans_member_status ON loans(member_id, status);

DELIMITER //
CREATE TRIGGER trg_loans_issue AFTER INSERT ON loans
FOR EACH ROW
BEGIN
  UPDATE books SET copies_available = copies_available - 1
  WHERE id = NEW.book_id AND copies_available > 0;
END//
DELIMITER ;

DELIMITER //
CREATE PROCEDURE compute_fine(IN loanId BIGINT, IN perDay DECIMAL(10,2))
BEGIN
  DECLARE due DATE;
  DECLARE ret DATE;
  DECLARE days_late INT;
  SELECT due_date, COALESCE(return_date, CURRENT_DATE()) INTO due, ret
    FROM loans WHERE id = loanId;
  SET days_late = GREATEST(DATEDIFF(ret, due), 0);
  IF days_late > 0 THEN
    INSERT INTO fines(loan_id, amount) VALUES(loanId, days_late * perDay);
  END IF;
END//
DELIMITER ;
