package com.facebook.posts.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import com.facebook.posts.dto.CommentDTO;
import com.facebook.posts.dto.PostDTO;
import com.facebook.posts.dto.Privacy;

@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String postedBy;
    private String postText;
    private String postImage;
    private String postVideo;
    private LocalDateTime timestamp;
    private Privacy privacy;
    private String sharedFrom;

    @ElementCollection
    @CollectionTable(name = "post_likes", joinColumns = @JoinColumn(name = "post_id"))
    private List<Long> likes;

    // For comments, if you want to store as JSON, you can serialize them in PostDTO instead of DB
    @ElementCollection
    @CollectionTable(name = "post_comments", joinColumns = @JoinColumn(name = "post_id"))
    private List<String> comments; // store comment text or JSON strings

    public Post() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getPostedBy() { return postedBy; }
    public void setPostedBy(String postedBy) { this.postedBy = postedBy; }

    public String getPostText() { return postText; }
    public void setPostText(String postText) { this.postText = postText; }

    public String getPostImage() { return postImage; }
    public void setPostImage(String postImage) { this.postImage = postImage; }

    public String getPostVideo() { return postVideo; }
    public void setPostVideo(String postVideo) { this.postVideo = postVideo; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Privacy getPrivacy() { return privacy; }
    public void setPrivacy(Privacy privacy) { this.privacy = privacy; }

    public String getSharedFrom() { return sharedFrom; }
    public void setSharedFrom(String sharedFrom) { this.sharedFrom = sharedFrom; }

    public List<Long> getLikes() { return likes; }
    public void setLikes(List<Long> likes) { this.likes = likes; }

    public List<String> getComments() { return comments; }
    public void setComments(List<String> comments) { this.comments = comments; }

    public PostDTO toDTO() {
        PostDTO dto = new PostDTO();
        dto.setId(this.id);
        dto.setUserId(this.userId);
        dto.setPostedBy(this.postedBy);
        dto.setPostText(this.postText);
        dto.setPostImage(this.postImage);
        dto.setPostVideo(this.postVideo);
        dto.setTimestamp(this.timestamp);
        dto.setPrivacy(this.privacy);
        dto.setSharedFrom(this.sharedFrom);
        dto.setLikes(this.likes);
        // comments should be converted back to CommentDTO if needed
        return dto;
    }
}
