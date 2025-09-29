package com.facebook.posts.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.facebook.posts.dto.FriendRequestDTO;

@Entity
@Table(name = "friend_requests") // table name in MySQL
public class FriendRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // MySQL auto-increment
    private Long id;

    private String sentFrom;
    private String sentTo;

    // Default constructor required by JPA
    public FriendRequest() {}

    // Getters & Setters
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getSentFrom() {
        return sentFrom;
    }
    public void setSentFrom(String sentFrom) {
        this.sentFrom = sentFrom;
    }

    public String getSentTo() {
        return sentTo;
    }
    public void setSentTo(String sentTo) {
        this.sentTo = sentTo;
    }

    // Entity → DTO conversion
    public FriendRequestDTO toDTO() {
        FriendRequestDTO dto = new FriendRequestDTO();
        dto.setId(this.id);
        dto.setSentFrom(this.sentFrom);
        dto.setSentTo(this.sentTo);
        return dto;
    }
}
