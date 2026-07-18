package com.library.dao;

import com.library.model.Member;

import java.sql.SQLException;
import java.util.List;

/**
 * Defines database operations related to library members.
 */
public interface MemberDAO {

    boolean addMember(Member member) throws SQLException;

    boolean updateMember(Member member) throws SQLException;

    boolean deleteMember(int memberId) throws SQLException;

    Member searchMember(int memberId) throws SQLException;

    List<Member> searchMember(String name) throws SQLException;

    List<Member> getAllMembers() throws SQLException;

    boolean memberExists(int memberId) throws SQLException;
}
