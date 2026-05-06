package com.dumva.submissionevaluation.presentation.util;

import com.dumva.submissionevaluation.application.dto.debug.DebugErrorResult;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ErrorParser {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static DebugErrorResult parse(String raw) {

        int start = raw.indexOf("DebugErrorResult[");
        if (start < 0) {
            throw new IllegalArgumentException("DebugErrorResult not found in: " + raw);
        }

        start += "DebugErrorResult[".length();
        int end = raw.lastIndexOf("]");

        String content = raw.substring(start, end);

        String[] parts = content.split(", (?=\\w+=)");
        String exitCode = null;
        String time = null;
        String stderr = null;

        for (String part : parts) {
            String[] kv = part.split("=", 2);
            switch (kv[0]) {
                case "exitCode" -> exitCode = kv[1];
                case "totalExecutionTimeMs" -> time = kv[1];
                case "stderr" -> stderr = kv[1];
            }
        }
        return new DebugErrorResult(
                Integer.parseInt(exitCode == null ? "0" : exitCode),
                Long.parseLong(time == null ? "0" : time),
                stderr
        );
    }

    public static String toJson(DebugErrorResult result) {
        try {
            return mapper.writeValueAsString(result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
