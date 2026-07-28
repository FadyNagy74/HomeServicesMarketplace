package com.homeservices.user.service;

import com.homeservices.user.entity.User;
import com.homeservices.user.repository.UserRepository;
import com.homeservices.user.UserInfo;
import com.homeservices.user.Results.Result;
import com.homeservices.user.SessionStoreUtil.Session;
import com.homeservices.user.SessionStoreUtil.SessionStoreUtil;

import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repo;
    private final RestTemplate restTemplate;
    private final SessionStoreUtil sessionStore;

    public UserService(UserRepository repo, SessionStoreUtil sessionStore) {
        this.repo = repo;
        this.restTemplate = new RestTemplate();
        this.sessionStore = sessionStore;
    }

    public Result register(String userName, String password, ProfessionType type, Double balance) {
        if (balance != null) {
            if (balance <= 0) {
                return new Result(false, "Initial balance must be greater than 0");
            }
        }
        if (type != null) {
            if (!isValidProfession(type)) {
                return new Result(false,
                        "Invalid profession. Please choose from the following: ELECTRICIAN, PLUMBER, PAINTER, CARPENTER, CLEANER, OTHER");
            }
        }
        if (repo.isUsernameTaken(userName)) {
            return new Result(false, "The username '" + userName + "' is already taken.");
        }
        User user = new User();
        user.setUsername(userName);
        user.setPassword(password);
        user.setProfessionType(type != null ? type.name() : null);

        Result addUserResult = repo.addUser(user);

        if (addUserResult.isSuccess()) {
            if (balance != null) {
                try {
                    String paymentUrl = "http://localhost:8082/payments/funds?userId=" + user.getId();
                    Map<String, Double> requestBody = new HashMap<>();
                    requestBody.put("balance", balance);

                    ResponseEntity<String> response = restTemplate.postForEntity(paymentUrl, requestBody, String.class);

                    if (response.getStatusCode().is2xxSuccessful()) {
                        return new Result(true, "Customer registered and wallet created successfully");
                    } else {
                        repo.deleteUser(user.getId());
                        return new Result(false, "Customer registeration failed");
                    }
                } catch (Exception e) {
                    repo.deleteUser(user.getId());
                    return new Result(false, "Customer registeration failed");
                }
            } else {
                return new Result(true, "Service Professional registered successfully");
            }
        }

        return addUserResult;
    }

    public Result login(String username, String password) {
        User user = repo.getUserByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            return new Result(false, "Invalid username or password");
        }
        List<String> roles = repo.getUserRoles(user.getId());
        String professionType = user.getProfessionType();
        Session session = new Session(user.getId(), user.getUsername(), professionType, roles.get(0));
        String sessionId = sessionStore.createSession(session);
        return new Result(true, "Login successful", sessionId);
    }

    public Result getAllUsers() {
        try {
            List<User> users = repo.getAllUsers();
            List<Map<String, String>> userList = new ArrayList<>();
            for (User user : users) {
                Map<String, String> userMap = new HashMap<>();
                userMap.put("username", user.getUsername());
                String type = user.getProfessionType();
                userMap.put("professionType", type != null ? type : "CUSTOMER");
                userList.add(userMap);
            }
            return new Result(true, "Users retrieved successfully", userList);

        } catch (Exception e) {
            e.printStackTrace();
            return new Result(false, "Failed to fetch users");
        }
    }

    public Result getUserInformation(Integer userId) {
        User user = repo.getUserById(userId);
        if (user == null) {
            return new Result(false, "user does not exist");
        }
        List<String> roles = repo.getUserRoles(userId);
        UserInfo userInfo = new UserInfo(user.getUsername(), user.getId(), user.getProfessionType(), roles);
        return new Result(true, "Users retrieved successfully", userInfo);
    }

    private boolean isValidProfession(ProfessionType type) {
        for (ProfessionType t : ProfessionType.values()) {
            if (t == type) {
                return true;
            }
        }
        return false;
    }

    public enum ProfessionType {
        ELECTRICIAN,
        PLUMBER,
        PAINTER,
        CARPENTER,
        CLEANER,
        OTHER
    }

}
