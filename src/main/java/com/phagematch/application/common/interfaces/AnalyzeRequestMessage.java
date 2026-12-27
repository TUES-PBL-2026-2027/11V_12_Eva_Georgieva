package com.phagematch.application.common.interfaces;

import java.util.UUID;

public record AnalyzeRequestMessage(UUID therapyRequestId, String strategyName) {
}
