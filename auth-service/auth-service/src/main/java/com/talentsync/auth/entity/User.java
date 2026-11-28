package com.talentsync.auth.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.talentsync.auth.enums.Role;
@Entity @Table(name="users") public class User {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long userId;
@Column(nullable=false,length=150) private String fullName;
@Column(nullable=false,unique=true,length=254) private String email;
@Column(nullable=false) private String password;
@Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
@Column(nullable=false,updatable=false) private LocalDateTime createdAt;
public User() {}
@PrePersist void init(){if(createdAt==null)createdAt=LocalDateTime.now(java.time.Clock.systemUTC());}
public Long getUserId(){return userId;} public void setUserId(Long value){this.userId=value;}
public String getFullName(){return fullName;} public void setFullName(String value){this.fullName=value;}
public String getEmail(){return email;} public void setEmail(String value){this.email=value;}
public String getPassword(){return password;} public void setPassword(String value){this.password=value;}
public Role getRole(){return role;} public void setRole(Role value){this.role=value;}
public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime value){this.createdAt=value;}
}
