package io.taraxacum.common.util;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Objects;

/**
 * 反射工具，移植自 JustEnoughGuide 的 ReflectionUtil（作者 Final_ROOT / balugaq / m1919810），
 * 去掉 Lombok / jspecify / Slimefun 依赖以保持 common 包独立。
 */
@SuppressWarnings({"unchecked", "unused"})
public final class ReflectionUtil {

    private ReflectionUtil() {
    }

    public static boolean setValue(Object object, String field, Object value) {
        try {
            Field declaredField = getField(object.getClass(), field);
            if (declaredField == null) {
                throw new NoSuchFieldException(field);
            }
            declaredField.setAccessible(true);
            declaredField.set(object, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return false;
        }
        return true;
    }

    public static Field getField(Class<?> clazz, String fieldName) {
        while (clazz != null && clazz != Object.class) {
            for (Field field : clazz.getDeclaredFields()) {
                if (field.getName().equals(fieldName)) {
                    return field;
                }
            }
            clazz = clazz.getSuperclass();
        }
        return null;
    }

    public static <T> boolean setStaticValue(Class<T> clazz, String field, Object value) {
        try {
            Field declaredField = getField(clazz, field);
            if (declaredField == null) {
                throw new NoSuchFieldException(field);
            }
            declaredField.setAccessible(true);
            declaredField.set(null, value);
            return true;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return false;
        }
    }

    public static Object getStaticValue(Class<?> clazz, String field) {
        try {
            Field declaredField = getField(clazz, field);
            if (declaredField == null) {
                throw new NoSuchFieldException(field);
            }
            declaredField.setAccessible(true);
            return declaredField.get(null);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return null;
        }
    }

    public static <T> T getStaticValue(Class<?> clazz, String field, Class<T> cast) {
        try {
            Field declaredField = getField(clazz, field);
            if (declaredField == null) {
                throw new NoSuchFieldException(field);
            }
            declaredField.setAccessible(true);
            return (T) declaredField.get(null);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return null;
        }
    }

    public static Method getMethod(Class<?> clazz, String methodName, boolean noargs) {
        Method fallback = null;
        while (clazz != null && clazz != Object.class) {
            for (Method method : clazz.getDeclaredMethods()) {
                if (!method.getName().equals(methodName)) {
                    continue;
                }
                if (method.getParameterTypes().length == 0) {
                    return method;
                }
                if (fallback == null) {
                    fallback = method;
                }
            }
            clazz = clazz.getSuperclass();
        }
        return noargs ? null : fallback;
    }

    public static Method getMethod(Class<?> clazz, String methodName) {
        while (clazz != null && clazz != Object.class) {
            for (Method method : clazz.getDeclaredMethods()) {
                if (method.getName().equals(methodName)) {
                    return method;
                }
            }
            clazz = clazz.getSuperclass();
        }
        return null;
    }

    public static Class<?> getClass(Class<?> clazz, String className) {
        while (clazz != null && clazz != Object.class) {
            if (clazz.getSimpleName().equals(className)) {
                return clazz;
            }
            clazz = clazz.getSuperclass();
        }
        return null;
    }

    public static <T> T getValue(Object object, String fieldName, Class<T> cast) {
        try {
            Field field = getField(object.getClass(), fieldName);
            if (field != null) {
                field.setAccessible(true);
                return (T) field.get(object);
            }
            return null;
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    public static Object getValue(Object object, String fieldName) {
        try {
            Field field = getField(object.getClass(), fieldName);
            if (field != null) {
                field.setAccessible(true);
                return field.get(object);
            }
            return null;
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    public static <T, V> T getProperty(Object o, Class<V> clazz, String fieldName) throws IllegalAccessException {
        Field field = getField(clazz, fieldName);
        if (field != null) {
            boolean b = field.canAccess(o);
            field.setAccessible(true);
            Object result = field.get(o);
            field.setAccessible(b);
            return (T) result;
        }
        return null;
    }

    public static Constructor<?> getConstructor(Class<?> clazz, Class<?>... parameterTypes) {
        try {
            return clazz.getDeclaredConstructor(parameterTypes);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    public static Object invokeMethod(Method method, Object instance, Object... args) {
        try {
            method.setAccessible(true);
            return method.invoke(instance, args);
        } catch (InvocationTargetException | IllegalAccessException e) {
            return null;
        }
    }

    public static Object invokeStaticMethod(Method method, Object... args) {
        return invokeMethod(method, (Object) null, args);
    }

    public static Method findMethod(Class<?> clazz, String methodName, Object... args) {
        if (args == null) {
            // findMethod(clazz, methodName, null) 里的 null 是一个显式的空参数
            return getMethod(clazz, methodName, 1);
        }

        boolean containsNull = false;
        for (Object arg : args) {
            if (arg == null) {
                containsNull = true;
                break;
            }
        }

        if (containsNull) {
            return getMethod(clazz, methodName, args.length);
        }

        return getMethod(
                clazz,
                methodName,
                Arrays.stream(args)
                        .filter(Objects::nonNull)
                        .map(Object::getClass)
                        .toArray(Class[]::new)
        );
    }

    public static Object invokeMethod(Object object, String methodName, Object... args) {
        Method method = findMethod(object.getClass(), methodName, args);
        if (method == null) {
            return null;
        }
        return invokeMethod(method, object, args);
    }

    public static Method getMethod(Class<?> clazz, String methodName, int parameterCount) {
        while (clazz != null && clazz != Object.class) {
            for (Method method : clazz.getDeclaredMethods()) {
                if (method.getName().equals(methodName) && method.getParameterTypes().length == parameterCount) {
                    return method;
                }
            }
            clazz = clazz.getSuperclass();
        }
        return null;
    }

    public static Method getMethod(Class<?> clazz, String methodName, Class<?>... parameterTypes) {
        while (clazz != null && clazz != Object.class) {
            for (Method method : clazz.getDeclaredMethods()) {
                if (!method.getName().equals(methodName) || method.getParameterTypes().length != parameterTypes.length) {
                    continue;
                }
                boolean match = true;
                for (int i = 0; i < parameterTypes.length; i++) {
                    if (wrapClass(method.getParameterTypes()[i]) != wrapClass(parameterTypes[i])) {
                        match = false;
                        break;
                    }
                }
                if (!match) {
                    match = true;
                    for (int i = 0; i < parameterTypes.length; i++) {
                        if (!wrapClass(method.getParameterTypes()[i]).isAssignableFrom(wrapClass(parameterTypes[i]))) {
                            match = false;
                            break;
                        }
                    }
                }
                if (match) {
                    return method;
                }
            }
            clazz = clazz.getSuperclass();
        }
        return null;
    }

    public static Class<?> wrapClass(Class<?> clazz) {
        return !clazz.isPrimitive()
                ? clazz
                : switch (clazz.getName()) {
                    case "boolean" -> Boolean.class;
                    case "byte" -> Byte.class;
                    case "char" -> Character.class;
                    case "double" -> Double.class;
                    case "float" -> Float.class;
                    case "int" -> Integer.class;
                    case "long" -> Long.class;
                    case "short" -> Short.class;
                    default -> clazz;
                };
    }

    public static Object invokeStaticMethod(Class<?> clazz, String methodName, Object... args) {
        Method method = findMethod(clazz, methodName, args);
        if (method == null) {
            return null;
        }
        return invokeStaticMethod(method, args);
    }

    public static Class<?> getCallerClass() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        if (stackTrace.length < 4) {
            return Object.class;
        }
        try {
            return Class.forName(stackTrace[3].getClassName());
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static String getCallerClassName() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        return stackTrace.length < 4 ? "null" : stackTrace[3].getClassName();
    }
}
