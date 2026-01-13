package com.semenihin.components;

import com.semenihin.annotations.Autowired;
import com.semenihin.annotations.Component;
import com.semenihin.lifecycle.InitializingBean;

@Component
public class UserController implements InitializingBean {

    @Autowired
    private UserService userService;

    private String initMessage;

    public UserService getUserService() {
        return userService;
    }

    public String getInitMessage() {
        return initMessage;
    }

    @Override
    public void afterPropertiesSet() {
        initMessage = "Controller Initialized with user: " + userService.getUserName();
    }
}
