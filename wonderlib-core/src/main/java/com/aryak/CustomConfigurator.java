package com.aryak;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.classic.spi.Configurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.slf4j.LoggerFactory;

import java.net.URL;

/**
 * Selects and programmatically loads the appropriate Logback XML configuration.
 */
public final class CustomConfigurator extends ContextAwareBase implements Configurator {

    private static final String LAMBDA_CONFIG = "logback-lambda.xml";
    private static final String DEFAULT_CONFIG = "logback-default.xml";

    public CustomConfigurator() {
        // TODO document why this constructor is empty
    }

    /**
     * Detects Lambda automatically; all other runtimes use the async JSON config.
     */
    public static void configureLogging() {
        doConfigure(System.getenv("AWS_LAMBDA_FUNCTION_NAME") != null);
    }

    /**
     * Loads the selected XML using Logback's configurator API.
     * For plain Java and Lambda, call before application loggers initialize.
     * For Spring Boot, call after {@code SpringApplication.run(...)} has
     * initialized its logging system.
     */
    public static void doConfigure(boolean isLambda) {
        String configName = isLambda ? LAMBDA_CONFIG : DEFAULT_CONFIG;
        URL configUrl = findConfig(configName);

        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        context.reset();

        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        try {
            configurator.doConfigure(configUrl);
        } catch (JoranException e) {
            throw new IllegalStateException("Failed to load Logback configuration: " + configName, e);
        }
    }

    /**
     * Uses AWS Lambda's environment marker to choose sync or async JSON.
     */
    public static void doConfigure() {
        doConfigure(System.getenv("AWS_LAMBDA_FUNCTION_NAME") != null);
    }

    private static URL findConfig(String configName) {
        ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
        URL configUrl = contextClassLoader == null ? null : contextClassLoader.getResource(configName);
        if (configUrl == null) {
            configUrl = CustomConfigurator.class.getClassLoader().getResource(configName);
        }
        if (configUrl == null) {
            throw new IllegalStateException("Logback configuration not found on the classpath: " + configName);
        }
        return configUrl;
    }

    @Override
    public ExecutionStatus configure(final LoggerContext context) {
        configureLogging();
        return ExecutionStatus.DO_NOT_INVOKE_NEXT_IF_ANY;
    }

}
