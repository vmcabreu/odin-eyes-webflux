package com.example.webfluxdemo.model;

public record AlertStats(long open, long acknowledged, long resolved, long criticalOpen, long total) {
}
