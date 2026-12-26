/*
 * This file is part of FastBoard, licensed under the MIT License.
 * Copyright (c) 2019 MrMicky
 * https://github.com/MrMicky-FR/FastBoard
 *
 * Modified for SNK France. The full license is in THIRD_PARTY_NOTICES.md.
 */

package eu.snk.tools;

import org.bukkit.Bukkit;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Predicate;

/** Finds the internal classes of Minecraft, whose package changes with the versions. */
public class FastReflection {
    private static final String NM_PACKAGE = "net.minecraft";
    /** Package of CraftBukkit. */
    public static final String OBC_PACKAGE = "org.bukkit.craftbukkit";
    /** Package of the Minecraft server, before 1.17. */
    public static final String NMS_PACKAGE = NM_PACKAGE + ".server";

    /** Version of the internal classes, for example {@code v1_17_R1}. */
    public static final String VERSION = Bukkit.getServer().getClass().getPackage().getName().substring(OBC_PACKAGE.length() + 1);

    private static final MethodType VOID_METHOD_TYPE = MethodType.methodType(void.class);
    private static final boolean NMS_REPACKAGED = optionalClass(NM_PACKAGE + ".network.protocol.Packet").isPresent();

    private static volatile Object theUnsafe;

    private FastReflection() {
        throw new UnsupportedOperationException();
    }

    /** {@return if the classes are sorted into packages, since Minecraft 1.17} */
    public static boolean isRepackaged() {
        return NMS_REPACKAGED;
    }

    /**
     * Build the full name of a Minecraft class.
     *
     * @param post1_17package package of the class since 1.17, or null
     * @param className short name of the class
     * @return the full name
     */
    public static String nmsClassName(String post1_17package, String className) {
        if (NMS_REPACKAGED) {
            String classPackage = post1_17package == null ? NM_PACKAGE : NM_PACKAGE + '.' + post1_17package;
            return classPackage + '.' + className;
        }
        return NMS_PACKAGE + '.' + VERSION + '.' + className;
    }

    /**
     * Find a Minecraft class.
     *
     * @param post1_17package package of the class since 1.17, or null
     * @param className short name of the class
     * @return the class
     * @throws ClassNotFoundException if this version of Minecraft does not have the class
     */
    public static Class<?> nmsClass(String post1_17package, String className) throws ClassNotFoundException {
        return Class.forName(nmsClassName(post1_17package, className));
    }

    /**
     * Find a Minecraft class which may not exist in this version.
     *
     * @param post1_17package package of the class since 1.17, or null
     * @param className short name of the class
     * @return the class, if it exists
     */
    public static Optional<Class<?>> nmsOptionalClass(String post1_17package, String className) {
        return optionalClass(nmsClassName(post1_17package, className));
    }

    /**
     * Build the full name of a CraftBukkit class.
     *
     * @param className name of the class, after the version
     * @return the full name
     */
    public static String obcClassName(String className) {
        return OBC_PACKAGE + '.' + VERSION + '.' + className;
    }

    /**
     * Find a CraftBukkit class.
     *
     * @param className name of the class, after the version
     * @return the class
     * @throws ClassNotFoundException if this version of CraftBukkit does not have the class
     */
    public static Class<?> obcClass(String className) throws ClassNotFoundException {
        return Class.forName(obcClassName(className));
    }

    /**
     * Find a CraftBukkit class which may not exist in this version.
     *
     * @param className name of the class, after the version
     * @return the class, if it exists
     */
    public static Optional<Class<?>> obcOptionalClass(String className) {
        return optionalClass(obcClassName(className));
    }

    /**
     * Find a class which may not exist.
     *
     * @param className full name of the class
     * @return the class, if it exists
     */
    public static Optional<Class<?>> optionalClass(String className) {
        try {
            return Optional.of(Class.forName(className));
        } catch (ClassNotFoundException e) {
            return Optional.empty();
        }
    }

    /**
     * Find a constant of an enum.
     *
     * @param enumClass class of the enum
     * @param enumName name of the constant
     * @return the constant
     */
    public static Object enumValueOf(Class<?> enumClass, String enumName) {
        return Enum.valueOf(enumClass.asSubclass(Enum.class), enumName);
    }

    /**
     * Find a constant of an enum whose names may have changed.
     *
     * @param enumClass class of the enum
     * @param enumName name of the constant
     * @param fallbackOrdinal position of the constant if the name does not exist
     * @return the constant
     */
    public static Object enumValueOf(Class<?> enumClass, String enumName, int fallbackOrdinal) {
        try {
            return enumValueOf(enumClass, enumName);
        } catch (IllegalArgumentException e) {
            Object[] constants = enumClass.getEnumConstants();
            if (constants.length > fallbackOrdinal) {
                return constants[fallbackOrdinal];
            }
            throw e;
        }
    }

    /**
     * Find a nested class.
     *
     * @param parentClass class which contains it
     * @param classPredicate condition that the nested class must match
     * @return the first matching class
     * @throws ClassNotFoundException if no nested class matches
     */
    public static Class<?> innerClass(Class<?> parentClass, Predicate<Class<?>> classPredicate) throws ClassNotFoundException {
        for (Class<?> innerClass : parentClass.getDeclaredClasses()) {
            if (classPredicate.test(innerClass)) {
                return innerClass;
            }
        }
        throw new ClassNotFoundException("No class in " + parentClass.getCanonicalName() + " matches the predicate.");
    }

    /**
     * Find a way to create a packet, even without public constructor.
     *
     * @param packetClass class of the packet
     * @param lookup access to the constructor
     * @return the constructor
     * @throws Exception if the packet cannot be created by reflection
     */
    public static PacketConstructor findPacketConstructor(Class<?> packetClass, MethodHandles.Lookup lookup) throws Exception {
        try {
            MethodHandle constructor = lookup.findConstructor(packetClass, VOID_METHOD_TYPE);
            return constructor::invoke;
        } catch (NoSuchMethodException | IllegalAccessException e) {
            // try below with Unsafe
        }

        if (theUnsafe == null) {
            synchronized (FastReflection.class) {
                if (theUnsafe == null) {
                    Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
                    Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
                    theUnsafeField.setAccessible(true);
                    theUnsafe = theUnsafeField.get(null);
                }
            }
        }

        Method allocateMethod = theUnsafe.getClass().getMethod("allocateInstance", Class.class);
        return () -> allocateMethod.invoke(theUnsafe, packetClass);
    }

    /** Creates an empty packet. */
    @FunctionalInterface
    public interface PacketConstructor {
        /**
         * Create the packet.
         *
         * @return the new packet
         * @throws Throwable if the constructor fails
         */
        Object invoke() throws Throwable;
    }
}
