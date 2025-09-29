package com.facebook.friend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.facebook.friend.dto.FriendListDTO;
import com.facebook.friend.entity.FriendList;
import com.facebook.friend.exception.FacebookException;
import com.facebook.friend.repository.FriendRepository;

@Service("friendListService")
@Transactional
public class FriendServiceImpl implements FriendService {

	private static final String FRIEND_LIST_NOT_FOUND = "Service.FRIEND_LIST_NOT_FOUND";

	@Autowired
	private FriendRepository friendRepository;

	@Override
	public Integer getFriendCount(Long userId) throws FacebookException {
		FriendList friendList = friendRepository.findByUserId(userId)
				.orElseThrow(() -> new FacebookException(FRIEND_LIST_NOT_FOUND));
		return friendList.getFriends().size();
	}

	@Override
	public FriendListDTO getFriendList(Long userId) throws FacebookException {
		FriendList friendList = friendRepository.findByUserId(userId)
				.orElseThrow(() -> new FacebookException(FRIEND_LIST_NOT_FOUND));
		return friendList.toDTO();
	}

	@Override
	public Boolean isExistingFriend(Long userId, Long friend) throws FacebookException {
		FriendList friendList = friendRepository.findByUserId(userId)
				.orElseThrow(() -> new FacebookException(FRIEND_LIST_NOT_FOUND));
		return friendList.getFriends().contains(friend);
	}

	@Override
	public void addFriend(Long userId, Long friend) throws FacebookException {
		add(userId, friend);
		add(friend, userId);
	}

	private void add(Long userId, Long friend) throws FacebookException {
		FriendList friendList = friendRepository.findByUserId(userId)
				.orElseThrow(() -> new FacebookException(FRIEND_LIST_NOT_FOUND));
		List<Long> friends = friendList.getFriends();
		if (!friends.contains(friend)) {
			friends.add(friend);
			friendList.setFriends(friends);
			friendRepository.save(friendList);
		}
	}

	@Override
	public void removeFriend(Long userId, Long friend) throws FacebookException {
		remove(userId, friend);
		remove(friend, userId);
	}

	private void remove(Long userId, Long friend) throws FacebookException {
		FriendList friendList = friendRepository.findByUserId(userId)
				.orElseThrow(() -> new FacebookException(FRIEND_LIST_NOT_FOUND));
		List<Long> friends = friendList.getFriends();
		friends.removeIf(f -> f.equals(friend));
		friendList.setFriends(friends);
		friendRepository.save(friendList);
	}

	@Override
	public void registerFriendList(Long userId) throws FacebookException {
		FriendList friendList = new FriendList();
		friendList.setUserId(userId);
		friendList.setFriends(new ArrayList<Long>());
		friendRepository.save(friendList);
	}
}
