/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.utils;

import com.google.common.collect.Lists;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/** Finds the classes of a package when the plugin is running, without external library. */
public final class ReflectionsReplacement {
    private ReflectionsReplacement() {}

    /**
     * List the classes of a package.
     *
     * @param packageName name of the package
     * @param classLoader class loader of the plugin
     * @return the full names of the classes
     * @throws IOException if the jar cannot be read
     */
    public static List<String> getClassNamesFromPackage(String packageName, ClassLoader classLoader) throws IOException {
        List<String> names = new ArrayList<>();

        String packagePath = packageName.replace(".", "/");
        URL packageURL = classLoader.getResource(packagePath);
        if (packageURL == null) {
            throw new IOException("Package not found: " + packageName);
        }

        if (packageURL.getProtocol().equals("jar")) {
            String jarPath = URLDecoder.decode(packageURL.getFile(), "UTF-8");
            // file:/path/to/file.jar!/package -> /path/to/file.jar
            String jarFileName = jarPath.substring(5, jarPath.indexOf("!"));

            try (JarFile jarFile = new JarFile(jarFileName)) {
                Enumeration<JarEntry> jarEntries = jarFile.entries();

                while (jarEntries.hasMoreElements()) {
                    String entryName = jarEntries.nextElement().getName();
                    if (entryName.startsWith(packagePath) && entryName.endsWith(".class")
                            && entryName.length() > packagePath.length() + 5) {
                        names.add(toClassName(entryName));
                    }
                }
            }
        } else {
            File[] files = new File(packageURL.getFile()).listFiles();

            if (files != null) {
                for (File file : files) {
                    names.add(toClassName(file.getName()));
                }
            }
        }

        return names;
    }

    private static String toClassName(String entryName) {
        return entryName.replace(".class", "").replace('/', '.');
    }

    /**
     * Find the classes of a package which extend another one.
     *
     * @param <T> parent class
     * @param clazz parent class
     * @param packageName name of the package
     * @param classLoader class loader of the plugin
     * @param ignore classes to skip
     * @return the subclasses
     * @throws Exception if a class cannot be read
     */
    public static <T> List<Class<? extends T>> getSubtypesOf(
            Class<T> clazz, String packageName, ClassLoader classLoader, Class<?>... ignore) throws Exception {
        List<Class<? extends T>> returnMe = Lists.newArrayList();
        List<Class<?>> ignores = Lists.newArrayList(ignore);

        for (String str : getClassNamesFromPackage(packageName, classLoader)) {
            Class<?> indi = Class.forName(str.replace(".class", ""));
            if (clazz.isAssignableFrom(indi) && !ignores.contains(indi)) {
                @SuppressWarnings("unchecked") Class<? extends T> extended = (Class<? extends T>) indi;
                returnMe.add(extended);
            }
        }
        return returnMe;
    }

    /**
     * Load a jar file.
     *
     * @param classPath class loader which receives the classes
     * @param file jar file
     * @throws Exception if the class loader refuses the file
     */
    public static void addFileToClasspath(ClassLoader classPath, File file) throws Exception {
        Method method = URLClassLoader.class.getDeclaredMethod("addURL", URL.class);
        method.setAccessible(true);
        method.invoke(classPath, file.toURI().toURL());
    }

    /**
     * Load a jar file into the system class loader.
     *
     * @param file jar file
     * @throws Exception if the class loader refuses the file
     */
    public static void addFileToClasspath(File file) throws Exception {
        addFileToClasspath(ClassLoader.getSystemClassLoader(), file);
    }
}
