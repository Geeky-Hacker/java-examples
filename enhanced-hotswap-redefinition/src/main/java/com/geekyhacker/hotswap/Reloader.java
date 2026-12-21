package com.geekyhacker.hotswap;

import com.sun.jdi.Bootstrap;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.AttachingConnector;
import com.sun.jdi.connect.IllegalConnectorArgumentsException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Reloader {

    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            System.err.println("usage: Reloader <debug port> <class name> <class file>");
            System.exit(2);
        }
        try {
            reload(Integer.parseInt(args[0]), args[1], Files.readAllBytes(Path.of(args[2])));
            System.out.println("reloaded " + args[1]);
        } catch (UnsupportedOperationException e) {
            System.out.println("rejected: " + e);
            System.exit(1);
        }
    }

    static void reload(int port, String className, byte[] classBytes)
            throws IOException, IllegalConnectorArgumentsException {
        AttachingConnector connector = Bootstrap.virtualMachineManager().attachingConnectors().stream()
                .filter(candidate -> candidate.name().equals("com.sun.jdi.SocketAttach"))
                .findFirst()
                .orElseThrow();
        var arguments = connector.defaultArguments();
        arguments.get("hostname").setValue("127.0.0.1");
        arguments.get("port").setValue(Integer.toString(port));

        VirtualMachine vm = connector.attach(arguments);
        try {
            ReferenceType type = vm.classesByName(className).stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(className + " is not loaded"));
            vm.redefineClasses(Map.of(type, classBytes));
        } finally {
            vm.dispose();
        }
    }
}
