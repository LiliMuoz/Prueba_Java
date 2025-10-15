package com.codeup.libronova.service.impl;

import com.codeup.libronova.dao.MemberDAO;
import com.codeup.libronova.model.Member;
import com.codeup.libronova.service.MemberService;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

/**
 * Implementation of MemberService interface
 * Handles business logic for member management
 */
public class MemberServiceImpl implements MemberService {
    
    private static final Logger LOGGER = Logger.getLogger(MemberServiceImpl.class.getName());
    private MemberDAO memberDAO;
    
    /**
     * Constructor
     */
    public MemberServiceImpl() {
        this.memberDAO = new MemberDAO();
    }
    
    @Override
    public boolean addMember(Member member) {
        if (!validateMember(member)) {
            LOGGER.warning("Invalid member data");
            return false;
        }
        
        try {

            Member existingMember = memberDAO.findByEmail(member.getEmail());
            if (existingMember != null) {
                LOGGER.warning("Member with email " + member.getEmail() + " already exists");
                return false;
            }
            
            int generatedId = memberDAO.insert(member);
            if (generatedId > 0) {
                member.setId(generatedId);
                LOGGER.info("Member added successfully with ID: " + generatedId);
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            LOGGER.severe("Error adding member: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public Member findMemberById(int id) {
        if (id <= 0) {
            LOGGER.warning("Invalid member ID: " + id);
            return null;
        }
        
        try {
            return memberDAO.findById(id);
        } catch (SQLException e) {
            LOGGER.severe("Error finding member by ID: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Member findMemberByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            LOGGER.warning("Invalid email");
            return null;
        }
        
        try {
            return memberDAO.findByEmail(email);
        } catch (SQLException e) {
            LOGGER.severe("Error finding member by email: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Member> findMembersByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            LOGGER.warning("Invalid name");
            return null;
        }
        
        try {
            return memberDAO.findByName(name);
        } catch (SQLException e) {
            LOGGER.severe("Error finding members by name: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Member> findMembersByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            LOGGER.warning("Invalid phone");
            return null;
        }
        
        try {
            return memberDAO.findByPhone(phone);
        } catch (SQLException e) {
            LOGGER.severe("Error finding members by phone: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Member> findMembersByNameAndEmail(String name, String email) {
        if ((name == null || name.trim().isEmpty()) && (email == null || email.trim().isEmpty())) {
            LOGGER.warning("Both name and email are empty");
            return null;
        }
        
        try {
            return memberDAO.findByNameAndEmail(name != null ? name : "", email != null ? email : "");
        } catch (SQLException e) {
            LOGGER.severe("Error finding members by name and email: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Member> searchMembers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            LOGGER.warning("Invalid search keyword");
            return null;
        }
        
        try {
            return memberDAO.searchMembers(keyword);
        } catch (SQLException e) {
            LOGGER.severe("Error searching members: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Member> getAllMembers() {
        try {
            return memberDAO.findAll();
        } catch (SQLException e) {
            LOGGER.severe("Error getting all members: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<Member> getActiveMembers() {
        try {
            return memberDAO.findActiveMembers();
        } catch (SQLException e) {
            LOGGER.severe("Error getting active members: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public boolean updateMember(Member member) {
        if (!validateMember(member) || member.getId() <= 0) {
            LOGGER.warning("Invalid member data for update");
            return false;
        }
        
        try {
           
            Member existingMember = memberDAO.findById(member.getId());
            if (existingMember == null) {
                LOGGER.warning("Member not found with ID: " + member.getId());
                return false;
            }
            
           
            if (!member.getEmail().equals(existingMember.getEmail())) {
                if (memberDAO.emailExists(member.getEmail(), member.getId())) {
                    LOGGER.warning("Email already exists: " + member.getEmail());
                    return false;
                }
            }
            
            boolean success = memberDAO.update(member);
            if (success) {
                LOGGER.info("Member updated successfully: " + member.getId());
            }
            return success;
            
        } catch (SQLException e) {
            LOGGER.severe("Error updating member: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean deleteMember(int id) {
        if (id <= 0) {
            LOGGER.warning("Invalid member ID for deletion: " + id);
            return false;
        }
        
        try {

            int activeLoanCount = memberDAO.getActiveLoanCount(id);
            if (activeLoanCount > 0) {
                LOGGER.warning("Cannot delete member with active loans: " + id);
                return false;
            }
            
            boolean success = memberDAO.delete(id);
            if (success) {
                LOGGER.info("Member deleted successfully: " + id);
            }
            return success;
            
        } catch (SQLException e) {
            LOGGER.severe("Error deleting member: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean activateMember(int id) {
        if (id <= 0) {
            LOGGER.warning("Invalid member ID for activation: " + id);
            return false;
        }
        
        try {
            boolean success = memberDAO.activateMember(id);
            if (success) {
                LOGGER.info("Member activated successfully: " + id);
            }
            return success;
            
        } catch (SQLException e) {
            LOGGER.severe("Error activating member: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean deactivateMember(int id) {
        if (id <= 0) {
            LOGGER.warning("Invalid member ID for deactivation: " + id);
            return false;
        }
        
        try {
            boolean success = memberDAO.deactivateMember(id);
            if (success) {
                LOGGER.info("Member deactivated successfully: " + id);
            }
            return success;
            
        } catch (SQLException e) {
            LOGGER.severe("Error deactivating member: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public int getMemberActiveLoanCount(int memberId) {
        if (memberId <= 0) {
            LOGGER.warning("Invalid member ID: " + memberId);
            return 0;
        }
        
        try {
            return memberDAO.getActiveLoanCount(memberId);
        } catch (SQLException e) {
            LOGGER.severe("Error getting member active loan count: " + e.getMessage());
            return 0;
        }
    }
    
    @Override
    public boolean validateMember(Member member) {
        if (member == null) {
            return false;
        }

        if (member.getName() == null || member.getName().trim().isEmpty()) {
            LOGGER.warning("Member name is required");
            return false;
        }
        
        if (member.getName().length() > 100) {
            LOGGER.warning("Member name is too long");
            return false;
        }

        if (member.getEmail() == null || member.getEmail().trim().isEmpty()) {
            LOGGER.warning("Member email is required");
            return false;
        }
        
        if (!isValidEmail(member.getEmail())) {
            LOGGER.warning("Invalid email format");
            return false;
        }

        if (member.getPhone() != null && !member.getPhone().trim().isEmpty()) {
            if (member.getPhone().length() > 20) {
                LOGGER.warning("Phone number is too long");
                return false;
            }
        }
        
        return true;
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }
}

