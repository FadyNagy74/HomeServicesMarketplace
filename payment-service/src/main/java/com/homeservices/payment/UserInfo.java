package com.homeservices.payment;

import java.util.List;

public class UserInfo {
    public String username;
    public int userId;
    public String professionType;
    public List<String> roles;

    public UserInfo(String username, int userId, String professionType, List<String> roles) {
        this.username = username;
        this.userId = userId;
        this.professionType = professionType;
        this.roles = roles;
    }

    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
}
