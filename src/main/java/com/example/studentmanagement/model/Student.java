package com.example.studentmanagement.model;

public class Student {
    private int studentId;
    private String fullName;
    private int age;
    private String gender;
    private String email;
    private String phoneNumber;
    private String course;
    private double marks;

    public Student() {
    }

    public Student(String fullName, int age, String gender, String email,
                   String phoneNumber, String course, double marks) {
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.course = course;
        this.marks = marks;
    }

    public Student(int studentId, String fullName, int age, String gender,
                   String email, String phoneNumber, String course, double marks) {
        this(fullName, age, gender, email, phoneNumber, course, marks);
        this.studentId = studentId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }
}
