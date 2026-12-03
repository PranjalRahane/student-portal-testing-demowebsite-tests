package com.student.utils;

/**
 * Live terminal output while tests run.
 *
 * Settings (pass on the command line):
 *   -Dlive.log=false     turn off ALL live lines (RUNNING / PASS / FAIL / steps / errors)
 *   -Dlive.steps=false   keep RUNNING / PASS / FAIL lines, hide the step-by-step lines
 * Both are ON by default.
 */
public final class Log {

    public static final boolean LIVE = Boolean.parseBoolean(System.getProperty("live.log", "true"));
    public static final boolean STEPS = LIVE && Boolean.parseBoolean(System.getProperty("live.steps", "true"));

    private Log() {
    }

    /** Test-level line, e.g. RUNNING / PASS / FAIL. */
    public static void info(String message) {
        if (LIVE) {
            System.out.println(message);
            System.out.flush();
        }
    }

    /** Step-level line, e.g. "Clicking [loginBtn]". */
    public static void step(String message) {
        if (STEPS) {
            System.out.println("          -> " + message);
            System.out.flush();
        }
    }

    /** Shown immediately when something goes wrong. */
    public static void error(String message) {
        if (LIVE) {
            System.out.println("          !! ERROR: " + message);
            System.out.flush();
        }
    }
}
