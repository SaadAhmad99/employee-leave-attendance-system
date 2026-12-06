
package com.elams.employeeleaveattendance.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.NoSuchElementException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Handle invalid input or arguments
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgumentException(
            IllegalArgumentException ex, Model model) {

        logger.warn("Invalid request: {}", ex.getMessage());

        model.addAttribute("errorTitle", "Invalid Request");
        model.addAttribute("errorMessage", ex.getMessage());

        return "error";
    }

    // Handle operations that cannot be performed
    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalStateException(
            IllegalStateException ex, Model model) {

        logger.warn("Operation rejected: {}", ex.getMessage());

        model.addAttribute("errorTitle", "Operation Not Allowed");
        model.addAttribute("errorMessage", ex.getMessage());

        return "error";
    }

    // Handle records that cannot be found
    @ExceptionHandler(NoSuchElementException.class)
    public String handleNotFoundException(
            NoSuchElementException ex, Model model) {

        logger.warn("Requested record not found: {}", ex.getMessage());

        model.addAttribute("errorTitle", "Record Not Found");
        model.addAttribute(
                "errorMessage",
                "The requested record could not be found."
        );

        return "error";
    }

    // Handle unexpected application errors
    @ExceptionHandler(Exception.class)
    public String handleGeneralException(
            Exception ex, Model model) {

        logger.error("Unexpected application error occurred.", ex);

        model.addAttribute("errorTitle", "Something Went Wrong");
        model.addAttribute(
                "errorMessage",
                "An unexpected error occurred. Please try again later."
        );

        return "error";
    }
}
