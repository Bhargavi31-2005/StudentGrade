/**
 * Student.java
 * Simple POJO (Plain Old Java Object) representing a Student record.
 * This demonstrates the OOP principle of Encapsulation:
 * fields are private and accessed only via getters/setters.
 */
public class Student {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String course;
    private String enrollmentDate;

    public Student() {
    }

    public Student(int id, String name, String email, String phone, String course, String enrollmentDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.course = course;
        this.enrollmentDate = enrollmentDate;
    }

    // Constructor used when creating a NEW student (no id yet)
    public Student(String name, String email, String phone, String course) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.course = course;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(String enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    /**
     * Converts this Student object into a JSON string.
     * (Written manually so the project has zero external JSON library
     * dependency beyond the MySQL JDBC driver.)
     */
    public String toJson() {
        return String.format(
            "{\"id\":%d,\"name\":\"%s\",\"email\":\"%s\",\"phone\":\"%s\",\"course\":\"%s\",\"enrollmentDate\":\"%s\"}",
            id,
            escape(name),
            escape(email),
            escape(phone),
            escape(course),
            escape(enrollmentDate)
        );
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
