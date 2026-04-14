package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.Member;
import com.example.library.repository.MemberRepository;
import com.example.library.exception.MemberNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MemberService {

    @Autowired
    private MemberRepository repo;

    public Member addMember(Member member) {
        member.setMembershipDate(LocalDate.now());
        return repo.save(member);
    }

    public List<Member> getAllMembers() {
        return repo.findAll();
    }

    public Member getMemberById(int id) {
        return repo.findById(id).orElseThrow(() -> new MemberNotFoundException("Member not found with ID: " + id));
    }

    public List<Book> getMemberBooks(int id) {
        Member member = getMemberById(id);
        return member.getIssuedBooks();
    }

    public Member updateMember(int id, Member updatedMember) {
        Member member = getMemberById(id);
        member.setName(updatedMember.getName());
        member.setEmail(updatedMember.getEmail());
        member.setPhone(updatedMember.getPhone());
        return repo.save(member);
    }

    public boolean deleteMember(int id) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Member> searchMembers(String query) {
        return repo.findByEmailContainingIgnoreCaseOrNameContainingIgnoreCase(query, query);
    }
}
