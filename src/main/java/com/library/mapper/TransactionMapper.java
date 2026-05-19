package com.library.mapper;

import com.library.dto.TransactionResponse;
import com.library.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "bookId",      source = "book.id")
    @Mapping(target = "bookTitle",   source = "book.title")
    @Mapping(target = "bookIsbn",    source = "book.isbn")
    @Mapping(target = "memberId",    source = "member.id")
    @Mapping(target = "memberName",  source = "member.name")
    @Mapping(target = "memberEmail", source = "member.email")
    TransactionResponse toResponse(Transaction transaction);
}
