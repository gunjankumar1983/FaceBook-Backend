package com.facebook.request.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.facebook.request.entity.FriendRequest;

@Repository
public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {

	// Find all requests received by a user, ordered by the sender
	List<FriendRequest> findAllBySentToOrderBySentFrom(String sentTo);

	// Find all requests sent by a user, ordered by the receiver
	List<FriendRequest> findAllBySentFromOrderBySentTo(String sentFrom);
	Optional<FriendRequest> findBySentFromAndSentTo(String sentFrom, String sentTo);
}
