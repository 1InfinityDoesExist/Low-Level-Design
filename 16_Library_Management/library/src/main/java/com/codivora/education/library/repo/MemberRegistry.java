package com.codivora.education.library.repo;

import com.codivora.education.library.domain.Member;
import com.codivora.education.library.exception.MemberNotFoundException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public final class MemberRegistry {
  private final Map<String, Member> members = new ConcurrentHashMap<>();

  public void register(Member member) {
    members.put(member.id(), member);
  }

  public Member find(String id) {
    Member member = members.get(id);
    if (member == null) {
      throw new MemberNotFoundException("no member with id " + id);
    }
    return member;
  }
}
