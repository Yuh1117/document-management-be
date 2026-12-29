package com.vpgh.dms.model.dto.processor;

/** {@code detail} says why the model cannot be used; null when it is available. */
public record ProcessorModelCheckResponse(boolean available, String detail) {
}
