package com.geekyhacker.springtoolsjmx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.geekyhacker.springtoolsjmx.JmxExposureChecker.JmxExposureReport;
import com.geekyhacker.springtoolsjmx.JmxExposureChecker.Risk;
import java.util.List;
import javax.management.MBeanServer;
import javax.management.MBeanServerFactory;
import javax.management.ObjectName;
import javax.management.remote.JMXAuthenticator;
import javax.management.remote.JMXConnector;
import javax.management.remote.JMXConnectorFactory;
import javax.management.remote.JMXConnectorServer;
import javax.management.remote.JMXConnectorServerFactory;
import javax.management.remote.JMXServiceURL;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class JmxExposureCheckerTest {

    @BeforeAll
    static void useLoopback() {
        System.setProperty("java.rmi.server.hostname", "127.0.0.1");
    }

    @Test
    void flagsRemotePortWithoutAuthenticationAsHigh() {
        JmxExposureReport report = JmxExposureChecker.analyze(List.of(
                "-Dcom.sun.management.jmxremote.port=33333",
                "-Dcom.sun.management.jmxremote.authenticate=false",
                "-Dcom.sun.management.jmxremote.ssl=false"));

        assertTrue(report.remoteJmxPort());
        assertTrue(report.authenticationDisabled());
        assertTrue(report.sslDisabled());
        assertEquals(Risk.HIGH, report.risk());
    }

    @Test
    void remotePortWithoutExplicitAuthSettingNeedsReview() {
        JmxExposureReport report = JmxExposureChecker.analyze(List.of(
                "-Dcom.sun.management.jmxremote.port=33333"));

        assertEquals(Risk.REVIEW, report.risk());
    }

    @Test
    void springJmxAloneIsNotARemoteExposure() {
        JmxExposureReport report = JmxExposureChecker.analyze(List.of(
                "-Xmx512m", "-Dspring.jmx.enabled=true"));

        assertTrue(report.springJmxEnabled());
        assertFalse(report.remoteJmxPort());
        assertEquals(Risk.NONE, report.risk());
    }

    @Test
    void unauthenticatedConnectorLetsAnonymousClientInvokeOperations() throws Exception {
        MBeanServer mbs = MBeanServerFactory.newMBeanServer();
        ObjectName name = new ObjectName("demo:type=Probe");
        mbs.registerMBean(new Probe(), name);

        JMXConnectorServer server = JMXConnectorServerFactory.newJMXConnectorServer(
                new JMXServiceURL("service:jmx:rmi://127.0.0.1"), null, mbs);
        server.start();
        try (JMXConnector client = JMXConnectorFactory.connect(server.getAddress())) {
            Object answer = client.getMBeanServerConnection().invoke(name, "whoAmI", null, null);
            assertEquals("anonymous client reached the MBean", answer);
        } finally {
            server.stop();
        }
    }

    @Test
    void authenticatedConnectorRejectsAnonymousClient() throws Exception {
        MBeanServer mbs = MBeanServerFactory.newMBeanServer();
        mbs.registerMBean(new Probe(), new ObjectName("demo:type=Probe"));

        JMXAuthenticator rejectAll = credentials -> {
            throw new SecurityException("credentials required");
        };
        Map<String, Object> env = new HashMap<>();
        env.put(JMXConnectorServer.AUTHENTICATOR, rejectAll);

        JMXConnectorServer server = JMXConnectorServerFactory.newJMXConnectorServer(
                new JMXServiceURL("service:jmx:rmi://127.0.0.1"), env, mbs);
        server.start();
        try {
            assertThrows(SecurityException.class,
                    () -> JMXConnectorFactory.connect(server.getAddress()).close());
        } finally {
            server.stop();
        }
    }
}
