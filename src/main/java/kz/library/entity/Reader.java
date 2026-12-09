package kz.library.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "readers", uniqueConstraints = @UniqueConstraint(name = "uk_readers_email", columnNames = "email"))
public class Reader {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false, length = 40)
    private String phone;

    protected Reader() {
    }

    public Reader(String fullName, String email, String phone) {
        update(fullName, email, phone);
    }

    public void update(String fullName, String email, String phone) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}
