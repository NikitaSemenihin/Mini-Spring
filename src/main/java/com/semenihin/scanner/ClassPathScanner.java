package com.semenihin.scanner;

import java.io.File;
import java.net.URL;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;


public class ClassPathScanner {
    public Set<Class<?>> scan(String basePackage) {
        Set<Class<?>> classes = new HashSet<>();

        String path = basePackage.replace('.', '/');
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        try {
            Enumeration<URL> resources = classLoader.getResources(path);

            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                File directory = new File(resource.getFile());

                if (directory.exists()) {
                    findClasses(directory, basePackage, classes);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to scan package", e);
        }

        return classes;
    }

    private void findClasses(File directory, String packageName, Set<Class<?>> classes) throws ClassNotFoundException {
        for (File file : Objects.requireNonNull(directory.listFiles())) {
            if (file.isDirectory()) {
                findClasses(file, packageName + "." + file.getName(), classes);
            }

            if (file.getName().endsWith(".class")) {
                String className = packageName + "." + file.getName().replace(".class", "");

                Class<?> clazz = Class.forName(className);
                classes.add(clazz);
            }
        }
    }
}
