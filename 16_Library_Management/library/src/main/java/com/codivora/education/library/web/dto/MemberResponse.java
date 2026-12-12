package com.codivora.education.library.web.dto;

import com.codivora.education.library.domain.Member;

public record MemberResponse(String id, String name, int activeLoans, String finesOwed) {
  public static MemberResponse from(Member member) {
    return new MemberResponse(
        member.id(),
        member.name(),
        member.account().activeLoans(),
        member.account().finesOwed().toString());
  }
}
