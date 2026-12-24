/*
 * Minimal JDK 8 stub for com.sun.squawk.builder.commands.MakeAPI.
 *
 * The original MakeAPI.java (and ToDoTaglet.java) use the com.sun.javadoc API
 * that was removed in JDK 8. They are only needed by the optional javadoc /
 * doccheck commands, not by `make`. This stub supplies the constants that
 * Jam.java references and lets the builder compile on JDK 8.
 */
package com.sun.squawk.builder.commands;

import com.sun.squawk.builder.Build;
import com.sun.squawk.builder.Command;

public class MakeAPI extends Command {

    public static final String SUITE_FILE_EXTENSION = ".suite";
    public static final String SUITE_FILE_EXTENSION_METADATA = ".metadata";
    public static final String SUITE_FILE_EXTENSION_API = ".api";

    public MakeAPI(Build env) {
        super(env, "makeapi");
    }

    public String getDescription() {
        return "API documentation (disabled on JDK 8; requires com.sun.javadoc)";
    }

    public void run(String[] args) {
        throw new UnsupportedOperationException("makeapi requires JDK 6 com.sun.javadoc");
    }
}
