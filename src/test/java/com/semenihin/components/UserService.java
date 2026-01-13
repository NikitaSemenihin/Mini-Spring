package com.semenihin.components;

import com.semenihin.annotations.Component;

@Component
public class UserService {

    public String getUserName() {
        return "Test User";
    }
}
