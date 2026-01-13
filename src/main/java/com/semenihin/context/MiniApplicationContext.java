package com.semenihin.context;

import com.semenihin.annotations.Autowired;
import com.semenihin.annotations.Component;
import com.semenihin.annotations.Scope;
import com.semenihin.lifecycle.InitializingBean;
import com.semenihin.scanner.ClassPathScanner;

import java.lang.reflect.Field;
import java.util.*;

public class MiniApplicationContext {
    private final Map<Class<?>, Object> singletonBeans = new HashMap<>();
    private final Set<Class<?>> componentClasses = new HashSet<>();

    public MiniApplicationContext(String basePackage) {
        scan(basePackage);
        instantiateSingletons();
        injectDependencies();
        invokeLifecycleCallbacks();
    }

    private void scan(String basePackage) {
        ClassPathScanner scanner = new ClassPathScanner();
        Set<Class<?>> classes = scanner.scan(basePackage);

        for (Class<?> clazz : classes) {
            if (clazz.isAnnotationPresent(Component.class)) {
                componentClasses.add(clazz);
            }
        }
    }

    private void instantiateSingletons() {
        for (Class<?> clazz : componentClasses) {
            if (isSingleton(clazz)) {
                Object instance = createInstance(clazz);
                singletonBeans.put(clazz, instance);
            }
        }
    }

    private boolean isSingleton(Class<?> clazz) {
        Scope scope = clazz.getAnnotation(Scope.class);
        return scope == null || "singleton".equals(scope.value());
    }

    private Object createInstance(Class<?> clazz) {
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create bean " + clazz, e);
        }
    }

    private void injectDependencies() {
        for (Object bean : singletonBeans.values()) {
            injectFields(bean);
        }
    }

    private void injectFields(Object bean) {
        for (Field field : bean.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(Autowired.class)) {
                Object dependency = getBean(field.getType());

                try {
                    field.setAccessible(true);
                    field.set(bean, dependency);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    public <T> T getBean(Class<T> type) {
        if (singletonBeans.containsKey(type)) {
            return type.cast(singletonBeans.get(type));
        }

        if (componentClasses.contains(type)) {
            Object instance = createInstance(type);
            injectFields(instance);
            invokeLifecycle(instance);
            return type.cast(instance);
        }

        throw new RuntimeException("No bean of type " + type);
    }

    private void invokeLifecycleCallbacks() {
        for (Object bean : singletonBeans.values()) {
            invokeLifecycle(bean);
        }
    }

    private void invokeLifecycle(Object bean) {
        if (bean instanceof InitializingBean) {
            ((InitializingBean) bean).afterPropertiesSet();
        }
    }
}
