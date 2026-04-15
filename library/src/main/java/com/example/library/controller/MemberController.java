package com.example.library.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.example.library.model.Book;
import com.example.library.model.Member;
import com.example.library.service.MemberService;

import java.util.List;

@RestController
@RequestMapping("/members")
public class MemberController {

    @Autowired
    private MemberService service;

    @PostMapping("/add")
    public Member addMember(@Valid @RequestBody Member member) {
        return service.addMember(member);
    }

    @GetMapping("/all")
    public List<Member> getAllMembers() {
        return service.getAllMembers();
    }

    @GetMapping("/{id}")
    public Member getMember(@PathVariable int id) {
        return service.getMemberById(id);
    }

    @GetMapping("/{id}/books")
    public List<Book> getMemberBooks(@PathVariable int id) {
        return service.getMemberBooks(id);
    }

    @PutMapping("/update/{id}")
    public Member updateMember(@PathVariable int id, @Valid @RequestBody Member member) {
        return service.updateMember(id, member);
    }

    @DeleteMapping("/delete/{id}")
    public String deleteMember(@PathVariable int id) {
        if (service.deleteMember(id)) {
            return "Member deleted";
        }
        return "Member not found"; 
    }

    @GetMapping("/search")
    public List<Member> searchMembers(@RequestParam String query) {
        return service.searchMembers(query);
    }
}
