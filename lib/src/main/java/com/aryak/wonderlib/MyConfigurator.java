package com.aryak.wonderlib;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Builds framework-neutral application configuration for Spring Boot, plain
 * Core Java, and AWS Lambda applications. The class has no Spring or AWS
 * dependencies, so it can be shared by all three kinds of applications.
 *
 * <p>Configuration lookup follows this precedence: values supplied directly
 * to the builder, environment variables, then JVM system properties.</p>
 */
public final class MyConfigurator {
    private MyConfigurator() {
    }

    public enum AppType {
        SPRING_BOOT,
        CORE_JAVA,
        LAMBDA
    }

    /** Immutable configuration snapshot safe to share across application code. */
    public static final class AppConfig {
        private final AppType appType;
        private final String applicationName;
        private final String environment;
        private final Map<String, String> values;

        private AppConfig(AppType appType, String applicationName, String environment,
                          Map<String, String> values) {
            this.appType = appType;
            this.applicationName = applicationName;
            this.environment = environment;
            this.values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
        }

        public AppType getAppType() {
            return appType;
        }

        public String getApplicationName() {
            return applicationName;
        }

        public String getEnvironment() {
            return environment;
        }

        /** Returns the resolved custom value, or an empty Optional when absent. */
        public Optional<String> get(String key) {
            return Optional.ofNullable(values.get(normalizeKey(key)));
        }

        public String getOrDefault(String key, String defaultValue) {
            return get(key).orElse(defaultValue);
        }

        public Map<String, String> asMap() {
            return values;
        }

        /**
         * Returns a copy suitable for Spring's MapPropertySource or a plain
         * Java properties adapter. Keys use the wonderlib.* namespace.
         */
        public Map<String, String> toPropertiesMap() {
            Map<String, String> properties = new LinkedHashMap<>();
            properties.put("wonderlib.app-type", appType.name().toLowerCase().replace('_', '-'));
            properties.put("wonderlib.application-name", applicationName);
            properties.put("wonderlib.environment", environment);
            values.forEach((key, value) -> properties.put("wonderlib." + key, value));
            return Collections.unmodifiableMap(properties);
        }
    }

    public static Builder forSpringBoot(String applicationName) {
        return new Builder(AppType.SPRING_BOOT, applicationName);
    }

    public static Builder forCoreJava(String applicationName) {
        return new Builder(AppType.CORE_JAVA, applicationName);
    }

    public static Builder forLambda(String applicationName) {
        return new Builder(AppType.LAMBDA, applicationName);
    }

    public static final class Builder {
        private final AppType appType;
        private final String applicationName;
        private String environment = "default";
        private final Map<String, String> values = new LinkedHashMap<>();
        private boolean readEnvironment = true;
        private boolean readSystemProperties = true;

        private Builder(AppType appType, String applicationName) {
            this.appType = Objects.requireNonNull(appType, "appType");
            this.applicationName = requireText(applicationName, "applicationName");
        }

        public Builder environment(String environment) {
            this.environment = requireText(environment, "environment");
            return this;
        }

        /** Adds an explicit value, which takes precedence over external sources. */
        public Builder set(String key, String value) {
            values.put(normalizeKey(key), Objects.requireNonNull(value, "value"));
            return this;
        }

        /** Reads environment variables in WONDERLIB_<KEY> form. */
        public Builder withEnvironmentVariables(boolean enabled) {
            this.readEnvironment = enabled;
            return this;
        }

        /** Reads JVM properties in wonderlib.<key> form. */
        public Builder withSystemProperties(boolean enabled) {
            this.readSystemProperties = enabled;
            return this;
        }

        public AppConfig build() {
            Map<String, String> resolved = new LinkedHashMap<>();
            if (readSystemProperties) {
                System.getProperties().forEach((key, value) -> {
                    String name = String.valueOf(key);
                    if (name.startsWith("wonderlib.") && value != null) {
                        resolved.put(normalizeKey(name.substring("wonderlib.".length())), String.valueOf(value));
                    }
                });
            }
            if (readEnvironment) {
                System.getenv().forEach((key, value) -> {
                    if (key.startsWith("WONDERLIB_") && value != null) {
                        resolved.put(normalizeKey(key.substring("WONDERLIB_".length())), value);
                    }
                });
            }
            resolved.putAll(values);
            return new AppConfig(appType, applicationName, environment, resolved);
        }
    }

    private static String normalizeKey(String key) {
        String normalized = requireText(key, "key").trim().toLowerCase().replace('_', '-');
        if (normalized.startsWith("wonderlib.")) {
            normalized = normalized.substring("wonderlib.".length());
        }
        return normalized;
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return trimmed;
    }
}
