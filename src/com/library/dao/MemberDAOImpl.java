package com.library.dao;

import com.library.db.DBConnection;
import com.library.model.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of MemberDAO.
 *
 * This class contains all SQL operations related to the members table.
 */
public class MemberDAOImpl implements MemberDAO {

    private static final String INSERT_MEMBER = """
            INSERT INTO members (name, email, phone, address)
            VALUES (?, ?, ?, ?)
            """;

    private static final String UPDATE_MEMBER = """
            UPDATE members
            SET name = ?, email = ?, phone = ?, address = ?
            WHERE member_id = ?
            """;

    private static final String DELETE_MEMBER = "DELETE FROM members WHERE member_id = ?";

    private static final String SELECT_MEMBER_BY_ID = """
            SELECT member_id, name, email, phone, address
            FROM members
            WHERE member_id = ?
            """;

    private static final String SELECT_MEMBERS_BY_NAME = """
            SELECT member_id, name, email, phone, address
            FROM members
            WHERE name LIKE ?
            ORDER BY name
            """;

    private static final String SELECT_ALL_MEMBERS = """
            SELECT member_id, name, email, phone, address
            FROM members
            ORDER BY member_id
            """;

    private static final String CHECK_MEMBER_EXISTS = """
            SELECT member_id
            FROM members
            WHERE member_id = ?
            """;

    @Override
    public boolean addMember(Member member) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(INSERT_MEMBER)) {

            preparedStatement.setString(1, member.getName());
            preparedStatement.setString(2, member.getEmail());
            preparedStatement.setString(3, member.getPhone());
            preparedStatement.setString(4, member.getAddress());

            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateMember(Member member) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_MEMBER)) {

            preparedStatement.setString(1, member.getName());
            preparedStatement.setString(2, member.getEmail());
            preparedStatement.setString(3, member.getPhone());
            preparedStatement.setString(4, member.getAddress());
            preparedStatement.setInt(5, member.getMemberId());

            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteMember(int memberId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(DELETE_MEMBER)) {

            preparedStatement.setInt(1, memberId);

            return preparedStatement.executeUpdate() > 0;
        }
    }

    @Override
    public Member searchMember(int memberId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_MEMBER_BY_ID)) {

            preparedStatement.setInt(1, memberId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapMember(resultSet);
                }
            }
        }

        return null;
    }

    @Override
    public List<Member> searchMember(String name) throws SQLException {
        List<Member> members = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_MEMBERS_BY_NAME)) {

            preparedStatement.setString(1, "%" + name + "%");

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    members.add(mapMember(resultSet));
                }
            }
        }

        return members;
    }

    @Override
    public List<Member> getAllMembers() throws SQLException {
        List<Member> members = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_ALL_MEMBERS);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                members.add(mapMember(resultSet));
            }
        }

        return members;
    }

    @Override
    public boolean memberExists(int memberId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(CHECK_MEMBER_EXISTS)) {

            preparedStatement.setInt(1, memberId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private Member mapMember(ResultSet resultSet) throws SQLException {
        return new Member(
                resultSet.getInt("member_id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("phone"),
                resultSet.getString("address")
        );
    }
}
