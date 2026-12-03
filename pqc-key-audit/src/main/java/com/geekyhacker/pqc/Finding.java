package com.geekyhacker.pqc;

public record Finding(String subject, String algorithm, int bits, Risk risk, String advice) {
}
