package com.facebook.user.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import com.facebook.user.dto.FriendRequestDTO;
import com.facebook.user.dto.HttpMessageDTO;
import com.facebook.user.dto.LoginDTO;
import com.facebook.user.dto.UserDTO;
import com.facebook.user.exception.FacebookException;
import com.facebook.user.service.UserService;
import com.facebook.user.utility.ErrorInfo;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@RestController
@CrossOrigin
@RequestMapping("/users")
@Validated
public class UserAPI {

    @Autowired
    private UserService userService;

    @Autowired
    private Environment environment;

    // Register a new user
    @PostMapping("/register")
    public ResponseEntity<UserDTO> registerUser(@RequestBody @Valid UserDTO userDTO) throws FacebookException {
        Long id = userService.registerUser(userDTO);
        userDTO.setId(id);
        this.registerFriendList(id);
        return new ResponseEntity<>(userDTO, HttpStatus.CREATED);
    }

    // Login user with circuit breaker
    @CircuitBreaker(name = "userService", fallbackMethod = "loginUserFallback")
    @PostMapping("/login")
    public ResponseEntity<Long> loginUser(@RequestBody @Valid LoginDTO loginDTO) throws FacebookException {
        return new ResponseEntity<>(userService.loginUser(loginDTO), HttpStatus.ACCEPTED);
    }

    // Reset password
    @PostMapping("/resetPassword")
    public ResponseEntity<HttpMessageDTO> resetPassword(@RequestBody @Valid LoginDTO loginDTO)
            throws FacebookException {
        userService.resetPassword(loginDTO);
        String msg = environment.getProperty("UserAPI.PASSWORD_RESET_SUCCESSFUL");
        return new ResponseEntity<>(new HttpMessageDTO(msg), HttpStatus.OK);
    }

    // Update user profile
    @PostMapping("/update")
    public ResponseEntity<HttpMessageDTO> updateUser(@RequestBody @Valid UserDTO userDTO) throws FacebookException {
        userService.updateUser(userDTO);
        String msg = environment.getProperty("UserAPI.USER_UPDATED_SUCCESSFULLY");
        return new ResponseEntity<>(new HttpMessageDTO(msg), HttpStatus.OK);
    }

    // Get profile by user ID
    @PostMapping("/get")
    public ResponseEntity<UserDTO> getProfile(@NotNull(message = "{userid.absent}") @RequestBody Long id)
            throws FacebookException {
        UserDTO userDTO = userService.getUser(id);
        return new ResponseEntity<>(userDTO, HttpStatus.OK);
    }

    // Search users by username (returns List)
    @PostMapping("/search")
    public ResponseEntity<List<UserDTO>> searchProfiles(
            @NotNull(message = "{username.absent}") @RequestBody String searchInput) {
        List<UserDTO> userDTOs = userService.searchUsers(searchInput);
        return new ResponseEntity<>(userDTOs, HttpStatus.OK);
    }

    // Get username by user ID
    @PostMapping("/get/username")
    public ResponseEntity<String> getUsername(@NotNull(message = "{userid.absent}") @RequestBody Long userId)
            throws FacebookException {
        String username = userService.getUsername(userId);
        return new ResponseEntity<>(username, HttpStatus.CREATED);
    }

    // Get user ID by username
    @PostMapping("/get/userid")
    public ResponseEntity<Long> getUserId(@NotNull(message = "{username.absent}") @RequestBody String username)
            throws FacebookException {
        Long userId = userService.getUserId(username);
        return new ResponseEntity<>(userId, HttpStatus.CREATED);
    }

    // Get friend suggestions
    @PostMapping("/suggestions")
    public ResponseEntity<List<UserDTO>> getSuggestions(@NotNull(message = "{userid.absent}") @RequestBody Long id) {
        // Fetch friend requests sent from this user
        List<FriendRequestDTO> fr = WebClient.create()
                .post()
                .uri("http://localhost:9400/requests/sentFrom/" + id)
                .retrieve()
                .bodyToFlux(FriendRequestDTO.class)
                .collectList()
                .block();

        // Fetch user's friend list
        List<Long> fl = WebClient.create()
                .post()
                .uri("http://localhost:9500/friends/get")
                .bodyValue(id)
                .retrieve()
                .bodyToFlux(Long.class)
                .collectList()
                .block();

        // Merge IDs to exclude
        List<Long> friends = new ArrayList<>();
        if (fr != null)
            fr.forEach(x -> friends.add(Long.valueOf(x.getSentTo())));
        if (fl != null)
            friends.addAll(fl);
        friends.add(id);

        // Filter users not in friends list
        List<UserDTO> users = userService.getAllUsers();
        List<UserDTO> suggestions = users.stream()
                .filter(x -> !friends.contains(x.getId()))
                .collect(Collectors.toList());

        return new ResponseEntity<>(suggestions, HttpStatus.OK);
    }

    // Get all users
    @GetMapping("/getAll")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return new ResponseEntity<>(userService.getAllUsers(), HttpStatus.OK);
    }

    // Register friend list for a new user
    public String registerFriendList(Long id) throws FacebookException {
        String url = "http://localhost:9500/friends/register";
        HttpMessageDTO messageDTO = WebClient.create()
                .post()
                .uri(url)
                .bodyValue(id)
                .retrieve()
                .bodyToMono(HttpMessageDTO.class)
                .block();

        if (messageDTO == null)
            throw new FacebookException("UserAPI.USER_FRIEND_LIST_NOT_FOUND");

        return messageDTO.getMessage();
    }

    // Circuit breaker fallback
    public ResponseEntity<ErrorInfo> loginUserFallback(LoginDTO loginDTO, Throwable throwable) {
        ErrorInfo errorInfo = new ErrorInfo();
        errorInfo.setErrorCode(HttpStatus.BAD_REQUEST.value());

        if (throwable.getMessage() != null && throwable.getMessage().contains("CircuitBreaker")) {
            errorInfo.setErrorMessage(throwable.getMessage());
        } else {
            errorInfo.setErrorMessage(environment.getProperty(throwable.getMessage()));
        }

        return new ResponseEntity<>(errorInfo, HttpStatus.BAD_REQUEST);
    }
}
