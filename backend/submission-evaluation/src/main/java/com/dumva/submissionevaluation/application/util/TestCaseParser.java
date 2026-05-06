package com.dumva.submissionevaluation.application.util;

import com.dumva.submissionevaluation.application.dto.assignment.AssignmentEvaluationResult;
import com.dumva.submissionevaluation.application.dto.debug.DebugEvaluationResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class TestCaseParser {
    private static final Pattern RESULT_LINE_PATTERN = Pattern.compile(
            "([🟢🔴])\\s+(PASSED|FAILED):\\s+(.*?)\\s*\\(([^,]+),\\s*([0-9.]+)s\\)"
    );
    private static final Pattern SUMMARY_PATTERN = Pattern.compile(
            "PASSED_COUNT\\s*:\\s*(\\d+)\\s*FAILED_COUNT\\s*:\\s*(\\d+)"
    );

    public static AssignmentEvaluationResult parseTestCaseSet(String log) {
        List<AssignmentEvaluationResult.TestCaseResult> results = new ArrayList<>();

        Matcher m = RESULT_LINE_PATTERN.matcher(log);
        while (m.find()) {
            boolean passed = "🟢".equals(m.group(1));
            String name = m.group(3).trim();
            double seconds = Double.parseDouble(m.group(5));
            long ms = Math.round(seconds * 1000);

            results.add(new AssignmentEvaluationResult.TestCaseResult(name, passed, ms));
        }

        Matcher summary = SUMMARY_PATTERN.matcher(log);
        int passedCount = 0;
        int failedCount = 0;
        if (summary.find()) {
            passedCount = Integer.parseInt(summary.group(1));
            failedCount = Integer.parseInt(summary.group(2));
        } else {
            // fallback
            passedCount = (int) results.stream().filter(r -> r.result()).count();
            failedCount = results.size() - passedCount;
        }

        boolean allPassed = (failedCount == 0) && (passedCount > 0);
        int totalCount = passedCount + failedCount;

        return new AssignmentEvaluationResult(allPassed, totalCount, passedCount, results);
    }

    public static DebugEvaluationResult.TestCaseResult parseTestCase(String log, String input, String output, boolean hidden) {
        String[] lines = log.split("\\R");
        String programOutput = null;
        int executionTimeMs = -1;
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("EXECUTION_TIME_MS=")) {
                executionTimeMs = Integer.parseInt(line.substring("EXECUTION_TIME_MS=".length()));
            } else if (!line.startsWith("[") && !line.isEmpty()) {
                programOutput = line;
            }
        }
        return new DebugEvaluationResult.TestCaseResult(
                output.equals(programOutput),
                executionTimeMs,
                100,
                hidden,
                new DebugEvaluationResult.TestCaseResult.TestCaseIO(input, output, programOutput)
        );
    }

    public static String parseStderr(String log) {
        return Arrays.stream(log.split("\n"))
                .filter(line -> line.contains("STDERR:"))
                .collect(Collectors.joining("\n"));
    }
}
