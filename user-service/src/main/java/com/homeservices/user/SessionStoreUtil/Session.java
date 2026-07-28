package com.homeservices.user.SessionStoreUtil;

public class Session {
    public Integer userId;
    public String username;
    public String professionType;
    public String roles;

    public Session() {
    }

    public Session(Integer userId, String username, String professionType, String roles) {
        this.userId = userId;
        this.username = username;
        this.professionType = professionType;
        this.roles = roles;
    }
}
