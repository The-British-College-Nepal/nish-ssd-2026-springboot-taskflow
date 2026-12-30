package com.ssd.taskflow.exception;

public class TaskAlreadyClaimedException extends RuntimeException {
    public TaskAlreadyClaimedException(Long id, String currentOwner) {
        super("Task " + id + " is already claimed by: " + currentOwner);
    }
}
