package com.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException ex,
                                         Model model) {

        model.addAttribute("errorMessage", ex.getMessage());

        return "error";
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public String handleDuplicate(DuplicateResourceException ex,
                                  Model model) {

        model.addAttribute("errorMessage", ex.getMessage());

        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception ex,
                                  Model model) {

        model.addAttribute("errorMessage", ex.getMessage());

        return "error";
    }
    
    @ExceptionHandler(BusinessValidationException.class)
    public String handleBusinessException(
            BusinessValidationException ex,
            Model model) {

        model.addAttribute("error",
                ex.getMessage());

        return "error/business-error";

    }

}
