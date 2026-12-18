package com.geekyhacker.slopsquatting;

public record Finding(Severity severity, Coordinate coordinate, String message) {
}
