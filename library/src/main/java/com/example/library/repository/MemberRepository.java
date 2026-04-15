package com.example.library.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.library.model.Member;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Integer> {
    List<Member> findByEmailContainingIgnoreCaseOrNameContainingIgnoreCase(String email, String name);
}
