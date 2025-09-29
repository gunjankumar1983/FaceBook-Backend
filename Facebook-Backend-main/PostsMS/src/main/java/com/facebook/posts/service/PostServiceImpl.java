package com.facebook.posts.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.facebook.posts.dto.CommentDTO;
import com.facebook.posts.dto.LikeDTO;
import com.facebook.posts.dto.PostDTO;
import com.facebook.posts.dto.Privacy;
import com.facebook.posts.entity.Post;
import com.facebook.posts.exception.FacebookException;
import com.facebook.posts.repository.PostRepository;

@Service("postService")
public class PostServiceImpl implements PostService {

    private static final String TIMESTAMP = "timestamp";
    private static final String POSTS_NOT_FOUND = "Service.POSTS_NOT_FOUND";

    @Autowired
    private PostRepository postRepository;

    @Override
    public void createPost(PostDTO postDTO) throws FacebookException {
        postDTO.setTimestamp(LocalDateTime.now());
        // No need for getNextSequenceId; MySQL auto-generates IDs
        postRepository.save(postDTO.toEntity());
    }

    @Override
    public void updatePost(PostDTO postDTO) throws FacebookException {
        Post post = postDTO.toEntity();
        postRepository.save(post);
    }

    @Override
    public void deletePost(Long id) throws FacebookException {
        postRepository.deleteById(id);
    }

    @Override
    public List<PostDTO> getMyRecentPosts(Long id) throws FacebookException {
        List<Post> recentPosts = postRepository.findTop4ByUserIdOrderByTimestampDesc(id);
        if (recentPosts.isEmpty()) throw new FacebookException(POSTS_NOT_FOUND);

        List<PostDTO> recentPostDTOs = new ArrayList<>();
        recentPosts.forEach(x -> recentPostDTOs.add(x.toDTO()));
        return recentPostDTOs;
    }

    @Override
    public List<PostDTO> getRecentPosts(Long id, List<Long> friends, String sortOption) throws FacebookException {
        Sort sort = Sort.by(TIMESTAMP).descending();
        List<Post> recentPosts = postRepository.findAllByUserIdOrPrivacyOrUserIdInAndPrivacy(
                id, Privacy.PUBLIC, friends, Privacy.FRIENDS, sort);

        List<PostDTO> recentPostDTOs = new ArrayList<>();
        recentPosts.forEach(x -> recentPostDTOs.add(x.toDTO()));

        recentPostDTOs.forEach(x -> {
            if (x.getLikes() == null) x.setLikes(new ArrayList<>());
            x.setHasLiked(x.getLikes().contains(id));
        });

        if (!sortOption.equalsIgnoreCase("recent")) return sortPosts(recentPostDTOs, sortOption);
        return recentPostDTOs;
    }

    private List<PostDTO> sortPosts(List<PostDTO> posts, String sortOption) {
        if (sortOption.equalsIgnoreCase("earlier")) {
            posts.sort(Comparator.comparing(PostDTO::getTimestamp));
        } else {
            posts.sort(Comparator.comparingInt(p -> p.getLikes().size()));
            Collections.reverse(posts);
        }
        return posts;
    }

    @Override
    public List<PostDTO> getUserPosts(Long id, String sortOption) throws FacebookException {
        Sort sort = Sort.by(TIMESTAMP).descending();
        List<Post> posts = postRepository.findAllByUserId(id, sort);

        List<PostDTO> postDTOs = new ArrayList<>();
        posts.forEach(x -> postDTOs.add(x.toDTO()));

        postDTOs.forEach(x -> {
            if (x.getLikes() == null) x.setLikes(new ArrayList<>());
            x.setHasLiked(x.getLikes().contains(id));
        });

        if (!sortOption.equalsIgnoreCase("recent")) return sortPosts(postDTOs, sortOption);
        return postDTOs;
    }

    @Override
    public List<PostDTO> getFriendPosts(Long id, Boolean isFriend, String sortOption) throws FacebookException {
        Sort sort = Sort.by(TIMESTAMP).descending();
        List<Privacy> privacy = new ArrayList<>();
        privacy.add(Privacy.PUBLIC);
        if (isFriend) privacy.add(Privacy.FRIENDS);

        List<Post> posts = postRepository.findAllByUserIdAndPrivacyIn(id, privacy, sort);

        List<PostDTO> postDTOs = new ArrayList<>();
        posts.forEach(x -> postDTOs.add(x.toDTO()));

        postDTOs.forEach(x -> {
            if (x.getLikes() == null) x.setLikes(new ArrayList<>());
            x.setHasLiked(x.getLikes().contains(id));
        });

        if (!sortOption.equalsIgnoreCase("recent")) return sortPosts(postDTOs, sortOption);
        return postDTOs;
    }

    @Override
    public void likePost(LikeDTO likeDTO) throws FacebookException {
        Post post = postRepository.findById(likeDTO.getPostId())
                .orElseThrow(() -> new FacebookException("Post not Found"));

        if (post.getLikes() == null) post.setLikes(new ArrayList<>());
        List<Long> likes = post.getLikes();

        if (likes.contains(likeDTO.getId())) likes.remove(likeDTO.getId());
        else likes.add(likeDTO.getId());

        postRepository.save(post);
    }

    @Override
    public void addComment(Long postId, CommentDTO commentDTO) throws FacebookException {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new FacebookException("Post not Found"));

        if (post.getComments() == null) post.setComments(new ArrayList<>());
        List<String> comments = post.getComments();
        // Save as JSON string or serialize CommentDTO if needed
        comments.add(commentDTO.toString());
        post.setComments(comments);

        postRepository.save(post);
    }

    @Override
    public Integer getPostCount(Long id) throws FacebookException {
        return postRepository.countByUserId(id);
    }

    @Override
    public Integer getPublicOnlyPostCount(Long id) throws FacebookException {
        return postRepository.countByUserIdAndPrivacy(id, Privacy.PUBLIC);
    }

    @Override
    public Integer getNonPrivatePostCount(Long id) throws FacebookException {
        List<Privacy> privacy = new ArrayList<>();
        privacy.add(Privacy.PUBLIC);
        privacy.add(Privacy.FRIENDS);
        return postRepository.countByUserIdAndPrivacyIn(id, privacy);
    }
}
