package com.semenihin.context;

import com.semenihin.components.PrototypeBean;
import com.semenihin.components.UserController;
import com.semenihin.components.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MiniApplicationContextTest {
    private MiniApplicationContext context;

    @BeforeEach
    void setUp() {
        context = new MiniApplicationContext("com.semenihin");
    }

    @Test
    void contextLoadsAndCreatesBeans() {
        UserService userService = context.getBean(UserService.class);
        UserController userController = context.getBean(UserController.class);

        assertNotNull(userService);
        assertNotNull(userController);
    }

    @Test
    void dependencyInjectionWorks() {
        UserController controller = context.getBean(UserController.class);
        assertNotNull(controller.getUserService());

        UserService serviceFromContext = context.getBean(UserService.class);
        assertSame(serviceFromContext, controller.getUserService());
    }

    @Test
    void lifecycleMethodIsCalledAfterDependencyInjection() {
        UserController controller = context.getBean(UserController.class);

        String initMessage = controller.getInitMessage();

        assertNotNull(initMessage);

        assertEquals("Controller Initialized with user: Test User", initMessage);
    }

    @Test
    void prototypeScopeCreateNewInstanceEachTime() {
        PrototypeBean bean1 = context.getBean(PrototypeBean.class);
        PrototypeBean bean2 = context.getBean(PrototypeBean.class);

        assertNotSame(bean1, bean2);
    }
}