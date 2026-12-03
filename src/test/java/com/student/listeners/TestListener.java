package com.student.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.student.base.BaseTest;
import com.student.utils.Log;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates two reports in the "reports" folder:
 *  1. Extent-Report.html      - detailed per-test report with screenshots on failure
 *  2. Automation-Summary.html - executed vs total, pass %, breakdown by test type
 * The same summary is also printed in the console.
 */
public class TestListener implements ITestListener {

    private static final String DIR = "reports";
    private static final String[] TYPES = {"Positive", "Negative", "Boundary", "Security", "UI"};

    private static ExtentReports extent;
    private static long startMillis;
    private static int totalTests;
    private static final AtomicInteger counter = new AtomicInteger();
    private static final ThreadLocal<ExtentTest> current = new ThreadLocal<>();
    private static final List<String[]> rows = Collections.synchronizedList(new ArrayList<>());
    private static final Set<String> handled = Collections.synchronizedSet(new HashSet<>());

    @Override
    public synchronized void onStart(ITestContext context) {
        if (extent != null) return;
        startMillis = System.currentTimeMillis();
        totalTests = context.getAllTestMethods().length;
        System.out.println();
        System.out.println("============== STUDENT PORTAL TEST RUN STARTED ==============");
        System.out.println(" Total test cases : " + totalTests);
        System.out.println(" Browser mode     : " + (Boolean.parseBoolean(System.getProperty("headless", "true"))
                ? "headless (runs in background, no window)" : "visible window"));
        System.out.println(" Test cases are running, please wait...");
        System.out.println(" Live progress and any error will be shown below.");
        System.out.println("==============================================================");
        try {
            Files.createDirectories(Paths.get(DIR));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        ExtentSparkReporter spark = new ExtentSparkReporter(DIR + "/Extent-Report.html");
        spark.config().setDocumentTitle("Student Portal - Test Report");
        spark.config().setReportName("Selenium Automation Report");
        spark.config().setTheme(Theme.STANDARD);
        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Application", "Student Portal");
        extent.setSystemInfo("Browser", "Google Chrome");
        extent.setSystemInfo("Framework", "Selenium WebDriver + Java + TestNG");
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
    }

    @Override
    public void onTestStart(ITestResult r) {
        current.set(begin(r));
    }

    @Override
    public void onTestSuccess(ITestResult r) {
        if (!handled.add(key(r, "P"))) return;
        ExtentTest t = take(r);
        t.pass("Test passed");
        record(r, "PASS");
        log("PASS", r);
    }

    @Override
    public void onTestFailure(ITestResult r) {
        if (!handled.add(key(r, "F"))) return;
        ExtentTest t = take(r);
        t.fail(r.getThrowable());
        Object instance = r.getInstance();
        if (instance instanceof BaseTest b && b.getDriver() != null) {
            try {
                String img = ((TakesScreenshot) b.getDriver()).getScreenshotAs(OutputType.BASE64);
                t.addScreenCaptureFromBase64String(img, "Screenshot at failure");
            } catch (Exception ignored) {
                // browser may already be closed
            }
        }
        record(r, "FAIL");
        log("FAIL", r);
    }

    @Override
    public void onTestSkipped(ITestResult r) {
        if (!handled.add(key(r, "S"))) return;
        ExtentTest t = take(r);
        Throwable th = r.getThrowable();
        t.skip(th != null ? "Skipped: " + th.getMessage() : "Skipped");
        record(r, "SKIP");
        log("SKIP", r);
    }

    @Override
    public void onFinish(ITestContext context) {
        extent.flush();
        int total = context.getAllTestMethods().length;
        int passed = context.getPassedTests().size();
        int failed = context.getFailedTests().size();
        int skipped = context.getSkippedTests().size();
        long elapsed = System.currentTimeMillis() - startMillis;
        try {
            writeSummary(total, passed, failed, skipped, elapsed);
        } catch (IOException e) {
            System.out.println("Could not write summary: " + e.getMessage());
        }
        printConsole(total, passed, failed, skipped);
        openSummary();
    }

    /** Opens Automation-Summary.html in your browser at the end. Turn off with -Dopen.report=false */
    private static void openSummary() {
        if (!Boolean.parseBoolean(System.getProperty("open.report", "true"))) return;
        try {
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().browse(Paths.get(DIR, "Automation-Summary.html").toAbsolutePath().toUri());
            }
        } catch (Exception | Error ignored) {
            // opening the browser is optional; the report files are already saved
        }
    }

    // ---------------------------------------------------------------- helpers

    private static String title(ITestResult r) {
        String d = r.getMethod().getDescription();
        return (d == null || d.isEmpty()) ? r.getName() : d;
    }

    /** Prints the live result line in the terminal, e.g. "   [PASS] TC02 - ... (3.1 s)". */
    private static void log(String status, ITestResult r) {
        long ms = Math.max(0, r.getEndMillis() - r.getStartMillis());
        String line = String.format("          [%s] %s  (%.1f s)", status, title(r), ms / 1000.0);
        if (status.equals("FAIL") && r.getThrowable() != null) {
            String msg = String.valueOf(r.getThrowable().getMessage());
            line += System.lineSeparator() + "                 reason: " + msg.split("\\R")[0];
        }
        Log.info(line);
    }

    /** Called from BaseTest.setUp so the "RUNNING" line appears before the browser steps. */
    public static String nextHeader(String title) {
        return String.format("%n[%d/%d] RUNNING  %s", counter.incrementAndGet(), totalTests, title);
    }

    private static String key(ITestResult r, String status) {
        return r.getTestClass().getName() + "." + r.getName() + "#" + status;
    }

    private static ExtentTest begin(ITestResult r) {
        ExtentTest t = extent.createTest(title(r));
        for (String g : r.getMethod().getGroups()) t.assignCategory(g);
        return t;
    }

    private static ExtentTest take(ITestResult r) {
        ExtentTest t = current.get();
        if (t == null) t = begin(r);
        current.remove();
        return t;
    }

    private static void record(ITestResult r, String status) {
        String d = title(r);
        int sep = d.indexOf(" - ");
        String id = sep > 0 ? d.substring(0, sep) : r.getName();
        String name = sep > 0 ? d.substring(sep + 3) : d;
        String[] groups = r.getMethod().getGroups();
        String type = groups.length > 0 ? groups[0] : "General";
        long ms = Math.max(0, r.getEndMillis() - r.getStartMillis());
        rows.add(new String[]{id, name, type, status, String.format("%.1f", ms / 1000.0)});
    }

    private static List<String[]> sortedRows() {
        List<String[]> snap;
        synchronized (rows) {
            snap = new ArrayList<>(rows);
        }
        snap.sort(Comparator.comparing((String[] x) -> x[0]));
        return snap;
    }

    private static Map<String, int[]> byType(List<String[]> snap) {
        Map<String, int[]> map = new LinkedHashMap<>();
        for (String t : TYPES) map.put(t, new int[4]); // total, pass, fail, skip
        for (String[] r : snap) {
            int[] c = map.computeIfAbsent(r[2], k -> new int[4]);
            c[0]++;
            if (r[3].equals("PASS")) c[1]++;
            else if (r[3].equals("FAIL")) c[2]++;
            else c[3]++;
        }
        map.values().removeIf(c -> c[0] == 0);
        return map;
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String pct(int part, int whole) {
        return whole == 0 ? "0.0" : String.format("%.1f", part * 100.0 / whole);
    }

    private static void printConsole(int total, int passed, int failed, int skipped) {
        int executed = passed + failed;
        System.out.println();
        System.out.println("==================== AUTOMATION SUMMARY ====================");
        System.out.println(" Total test cases (planned) : " + total);
        System.out.println(" Automated                  : " + total + " (100%)");
        System.out.println(" Executed                   : " + executed + " of " + total + " (" + pct(executed, total) + "%)");
        System.out.println(" Passed                     : " + passed);
        System.out.println(" Failed                     : " + failed);
        System.out.println(" Skipped / Not executed     : " + skipped);
        System.out.println(" Pass percentage            : " + pct(passed, executed) + "%");
        System.out.println("------------------------------------------------------------");
        for (Map.Entry<String, int[]> e : byType(sortedRows()).entrySet()) {
            int[] c = e.getValue();
            System.out.printf(" %-9s total=%-3d pass=%-3d fail=%-3d skip=%d%n", e.getKey(), c[0], c[1], c[2], c[3]);
        }
        System.out.println("============================================================");
        System.out.println(" HTML REPORTS GENERATED (Ctrl+Click a link to open):");
        System.out.println(" Summary report  : " + Paths.get(DIR, "Automation-Summary.html").toAbsolutePath().toUri());
        System.out.println(" Detailed report : " + Paths.get(DIR, "Extent-Report.html").toAbsolutePath().toUri());
        System.out.println();
    }

    private static void writeSummary(int total, int passed, int failed, int skipped, long elapsedMs) throws IOException {
        int executed = passed + failed;
        List<String[]> snap = sortedRows();
        String when = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

        StringBuilder h = new StringBuilder();
        h.append("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Automation Summary</title><style>")
         .append("body{font-family:Arial,sans-serif;background:#f4f6f8;margin:0;padding:30px;color:#222}")
         .append("h1{margin:0 0 4px}h2{margin-top:32px}.sub{color:#666;margin-bottom:24px}")
         .append(".cards{display:flex;gap:14px;flex-wrap:wrap}")
         .append(".card{background:#fff;border-radius:8px;padding:16px 22px;min-width:130px;box-shadow:0 1px 4px rgba(0,0,0,.12);text-align:center}")
         .append(".card b{display:block;font-size:30px;margin-bottom:4px}")
         .append("table{border-collapse:collapse;width:100%;background:#fff;box-shadow:0 1px 4px rgba(0,0,0,.12)}")
         .append("th,td{padding:9px 12px;border-bottom:1px solid #e5e5e5;text-align:left}th{background:#2c3e50;color:#fff}")
         .append(".PASS{color:#1e8e3e;font-weight:bold}.FAIL{color:#d93025;font-weight:bold}.SKIP{color:#e37400;font-weight:bold}")
         .append(".bar{height:18px;background:#e0e0e0;border-radius:9px;overflow:hidden}.bar div{height:100%;background:#1e8e3e}")
         .append("</style></head><body>");
        h.append("<h1>Student Portal - Automation Summary</h1>");
        h.append("<div class='sub'>Generated: ").append(when)
         .append(" | Duration: ").append(String.format("%.1f", elapsedMs / 1000.0)).append(" s")
         .append(" | Selenium WebDriver + Java + TestNG</div>");

        h.append("<div class='cards'>");
        card(h, String.valueOf(total), "Total Test Cases");
        card(h, total + " (100%)", "Automated");
        card(h, executed + " / " + total, "Executed");
        card(h, String.valueOf(passed), "Passed");
        card(h, String.valueOf(failed), "Failed");
        card(h, String.valueOf(skipped), "Skipped");
        card(h, pct(passed, executed) + "%", "Pass Rate");
        h.append("</div>");

        h.append("<h2>Execution progress</h2><p>").append(executed).append(" of ").append(total)
         .append(" test cases executed (").append(pct(executed, total)).append("%)</p>")
         .append("<div class='bar'><div style='width:").append(pct(executed, total)).append("%'></div></div>");

        h.append("<h2>Results by test type</h2><table><tr><th>Type</th><th>Total</th><th>Passed</th><th>Failed</th><th>Skipped</th><th>Pass %</th></tr>");
        for (Map.Entry<String, int[]> e : byType(snap).entrySet()) {
            int[] c = e.getValue();
            h.append("<tr><td>").append(esc(e.getKey())).append("</td><td>").append(c[0]).append("</td><td>")
             .append(c[1]).append("</td><td>").append(c[2]).append("</td><td>").append(c[3]).append("</td><td>")
             .append(pct(c[1], c[1] + c[2])).append("%</td></tr>");
        }
        h.append("</table>");

        h.append("<h2>Test case details</h2><table><tr><th>ID</th><th>Scenario</th><th>Type</th><th>Status</th><th>Time (s)</th></tr>");
        for (String[] r : snap) {
            h.append("<tr><td>").append(esc(r[0])).append("</td><td>").append(esc(r[1])).append("</td><td>")
             .append(esc(r[2])).append("</td><td class='").append(r[3]).append("'>").append(r[3]).append("</td><td>")
             .append(r[4]).append("</td></tr>");
        }
        h.append("</table><p style='margin-top:24px'>For screenshots and stack traces open <b>Extent-Report.html</b>.</p></body></html>");

        Path out = Paths.get(DIR, "Automation-Summary.html");
        Files.createDirectories(out.getParent());
        Files.writeString(out, h.toString());
    }

    private static void card(StringBuilder h, String value, String label) {
        h.append("<div class='card'><b>").append(value).append("</b>").append(label).append("</div>");
    }
}
