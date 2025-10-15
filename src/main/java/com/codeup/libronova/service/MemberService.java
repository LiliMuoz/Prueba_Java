package com.codeup.libronova.service;

import com.codeup.libronova.model.Member;
import java.util.List;

/**
 * Service interface for Member management
 * Defines business logic operations for library members
 */
public interface MemberService {
    
    
    boolean addMember(Member member);
    
    Member findMemberById(int id);
    
    Member findMemberByEmail(String email);
    
    List<Member> findMembersByName(String name);
    
    List<Member> findMembersByPhone(String phone);
    
    List<Member> findMembersByNameAndEmail(String name, String email);
    
    List<Member> searchMembers(String keyword);
    
    List<Member> getAllMembers();
    
    List<Member> getActiveMembers();
    
    boolean updateMember(Member member);
    
    boolean deleteMember(int id);
    
    boolean activateMember(int id);
    
    boolean deactivateMember(int id);
    
    int getMemberActiveLoanCount(int memberId);
    
    boolean validateMember(Member member);
}

