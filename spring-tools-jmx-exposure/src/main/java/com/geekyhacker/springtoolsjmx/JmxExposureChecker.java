package com.geekyhacker.springtoolsjmx;

import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class JmxExposureChecker {

    public enum Risk { NONE, REVIEW, HIGH }

    public record JmxExposureReport(boolean springJmxEnabled,
                                    boolean remoteJmxPort,
                                    boolean authenticationDisabled,
                                    boolean sslDisabled,
                                    Risk risk) {
    }

    private JmxExposureChecker() {
    }

    public static JmxExposureReport analyze(List<String> jvmArgs) {
        Map<String, String> props = parseSystemProperties(jvmArgs);

        boolean springJmx = "true".equalsIgnoreCase(props.get("spring.jmx.enabled"));
        boolean remotePort = props.containsKey("com.sun.management.jmxremote.port");
        boolean authOff = "false".equalsIgnoreCase(props.get("com.sun.management.jmxremote.authenticate"));
        boolean sslOff = "false".equalsIgnoreCase(props.get("com.sun.management.jmxremote.ssl"));

        Risk risk = Risk.NONE;
        if (remotePort) {
            risk = authOff ? Risk.HIGH : Risk.REVIEW;
        }
        return new JmxExposureReport(springJmx, remotePort, authOff, sslOff, risk);
    }

    static Map<String, String> parseSystemProperties(List<String> jvmArgs) {
        Map<String, String> props = new HashMap<>();
        for (String arg : jvmArgs) {
            if (!arg.startsWith("-D")) {
                continue;
            }
            String body = arg.substring(2);
            int eq = body.indexOf('=');
            if (eq < 0) {
                props.put(body, "");
            } else {
                props.put(body.substring(0, eq), body.substring(eq + 1));
            }
        }
        return props;
    }

    public static void main(String[] args) {
        JmxExposureReport report = analyze(ManagementFactory.getRuntimeMXBean().getInputArguments());
        System.out.println("Spring JMX enabled: " + report.springJmxEnabled());
        System.out.println("Remote JMX port: " + report.remoteJmxPort());
        System.out.println("Authentication disabled: " + report.authenticationDisabled());
        System.out.println("SSL disabled: " + report.sslDisabled());
        System.out.println("Risk: " + report.risk());
    }
}
