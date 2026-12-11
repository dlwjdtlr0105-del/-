
package com.clipart.util;

public class ClassInputValidator {

    public static String validateId(String id) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                "ID를 입력해야 합니다.");
        }

        id = id.trim();

        if (id.length() > 8) {
            throw new IllegalArgumentException(
                "ID는 8자 이내여야 합니다.");
        }

        return id;
    }

    public static String validateName(String className) {

        if (className == null || className.isBlank()) {
            throw new IllegalArgumentException(
                "분류명을 입력해야 합니다.");
        }

        className = className.trim();

        if (className.length() > 12) {
            throw new IllegalArgumentException(
                "분류명은 12자 이내여야 합니다.");
        }

        return className;
    }
}

