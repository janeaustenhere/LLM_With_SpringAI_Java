package com.example.ai_assistance.exception;

public class ToolLimitExceededException
        extends RuntimeException {

    public ToolLimitExceededException(int limit) {

        super("Maximum tool calling rounds exceeded: " + limit);
    }
}