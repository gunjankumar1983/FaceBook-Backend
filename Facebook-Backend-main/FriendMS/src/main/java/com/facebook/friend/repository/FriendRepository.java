package com.facebook.friend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.facebook.friend.entity.FriendList;

@Repository
public interface FriendRepository extends JpaRepository<FriendList, Long> {
	Optional<FriendList> findByUserId(Long userId);
}
