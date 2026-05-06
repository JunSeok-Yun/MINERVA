package com.dumva.submissionevaluation.infrastructure.gms.dto;

import java.util.List;
import java.util.Map;

public record GmsRequest(
        String model,
        List<Map<String, String>> messages
) {}