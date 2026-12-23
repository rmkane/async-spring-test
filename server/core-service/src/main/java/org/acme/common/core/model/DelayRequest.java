package org.acme.common.core.model;

/**
 * Incoming payload: how long the server should sleep, in milliseconds.
 */
public record DelayRequest(long timeoutMs) {
}
