package com.facebook.posts.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.facebook.posts.dto.Privacy;
import com.facebook.posts.entity.Post;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    // Get latest 4 posts by user
    List<Post> findTop4ByUserIdOrderByTimestampDesc(Long userId);

    // Get posts excluding a specific user and privacy setting (paged)
    Page<Post> findAllByUserIdNotAndPrivacyNot(Long userId, Privacy privacySetting, Pageable pageable);

    // Get all posts by user with sorting
    List<Post> findAllByUserId(Long userId, Sort sort);

    // Get all posts by user with multiple privacy options
    List<Post> findAllByUserIdAndPrivacyIn(Long userId, List<Privacy> privacyList, Sort sort);

    // Count posts by user
    Integer countByUserId(Long userId);

    // Count posts by user with specific privacy
    Integer countByUserIdAndPrivacy(Long userId, Privacy privacy);

    // Count posts by user with multiple privacy options
    Integer countByUserIdAndPrivacyIn(Long userId, List<Privacy> privacyList);

    // Complex OR condition: userId OR privacy OR (userId IN list AND privacy)
    List<Post> findAllByUserIdOrPrivacyOrUserIdInAndPrivacy(
            Long userId, Privacy privacy1, List<Long> userIds, Privacy privacy2, Sort sort);
}
