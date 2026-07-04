package com.library.management.mapper;

import com.library.management.dto.response.BookIssueResponse;
import com.library.management.entity.BookIssue;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BookIssueMapper {

    @Mapping(target = "bookId", source = "bookIssue.book.id")
    @Mapping(target = "bookTitle", source = "bookIssue.book.title")
    @Mapping(target = "bookIsbn", source = "bookIssue.book.isbn")
    @Mapping(target = "issuedByName", source = "bookIssue.issuedBy.fullName")
    @Mapping(target = "issuedById", source = "bookIssue.issuedBy.id")
    @Mapping(target = "studentName", source = "bookIssue.student.fullName")
    @Mapping(target = "studentId", source = "bookIssue.student.id")
    @Mapping(target = "studentEmail", source = "bookIssue.student.email")
    @Mapping(target = "isOverdue", expression = "java(isOverdue(bookIssue))")
    @Mapping(target = "overdueDays", expression = "java(calculateOverdueDays(bookIssue))")
    BookIssueResponse toResponse(BookIssue bookIssue);

    default boolean isOverdue(BookIssue bookIssue) {
        return bookIssue.getReturnDate() == null
                && bookIssue.getDueDate().isBefore(LocalDateTime.now())
                && (bookIssue.getStatus() == BookIssue.IssueStatus.ISSUED
                || bookIssue.getStatus() == BookIssue.IssueStatus.RENEWED
                || bookIssue.getStatus() == BookIssue.IssueStatus.OVERDUE);
    }

    default long calculateOverdueDays(BookIssue bookIssue) {
        if (bookIssue.getReturnDate() != null && bookIssue.getDueDate().isBefore(bookIssue.getReturnDate())) {
            return ChronoUnit.DAYS.between(bookIssue.getDueDate(), bookIssue.getReturnDate());
        } else if (bookIssue.getReturnDate() == null && bookIssue.getDueDate().isBefore(LocalDateTime.now())) {
            return ChronoUnit.DAYS.between(bookIssue.getDueDate(), LocalDateTime.now());
        }
        return 0;
    }
}
