package com.example.studentmanagement.dao;

import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDAO {
    private static final String SELECT_COLUMNS =
            "student_id, full_name, age, gender, email, phone_number, course, marks";

    public int addStudent(Student student) throws SQLException {
        String sql = """
                INSERT INTO students (full_name, age, gender, email, phone_number, course, marks)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setStudentDetails(statement, student);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new SQLException("The database did not return the generated student ID.");
        } catch (SQLException exception) {
            if (isDuplicateKey(exception)) {
                throw new DuplicateEmailException(student.getEmail());
            }
            throw exception;
        }
    }

    public List<Student> findAllStudents() throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM students ORDER BY student_id";
        List<Student> students = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                students.add(mapStudent(results));
            }
        }
        return students;
    }

    public Optional<Student> findStudentById(int studentId) throws SQLException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM students WHERE student_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return Optional.of(mapStudent(results));
                }
            }
        }
        return Optional.empty();
    }

    public boolean updateStudent(Student student) throws SQLException {
        String sql = """
                UPDATE students
                SET full_name = ?, age = ?, gender = ?, email = ?, phone_number = ?, course = ?, marks = ?
                WHERE student_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setStudentDetails(statement, student);
            statement.setInt(8, student.getStudentId());
            return statement.executeUpdate() > 0;
        } catch (SQLException exception) {
            if (isDuplicateKey(exception)) {
                throw new DuplicateEmailException(student.getEmail());
            }
            throw exception;
        }
    }

    public boolean deleteStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            return statement.executeUpdate() > 0;
        }
    }

    private static void setStudentDetails(PreparedStatement statement, Student student)
            throws SQLException {
        statement.setString(1, student.getFullName());
        statement.setInt(2, student.getAge());
        statement.setString(3, student.getGender());
        statement.setString(4, student.getEmail());
        statement.setString(5, student.getPhoneNumber());
        statement.setString(6, student.getCourse());
        statement.setDouble(7, student.getMarks());
    }

    private static Student mapStudent(ResultSet results) throws SQLException {
        return new Student(
                results.getInt("student_id"),
                results.getString("full_name"),
                results.getInt("age"),
                results.getString("gender"),
                results.getString("email"),
                results.getString("phone_number"),
                results.getString("course"),
                results.getDouble("marks"));
    }

    private static boolean isDuplicateKey(SQLException exception) {
        for (SQLException current = exception; current != null; current = current.getNextException()) {
            if (current.getErrorCode() == 1062) {
                return true;
            }
        }
        return false;
    }
}
