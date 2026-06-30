package com.tts.exception;


import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    // Handle UserNotFoundException → redirect to login with error message
    @ExceptionHandler(UserNotFoundException.class)
    public String handleUserNotFound(UserNotFoundException ex,
                                     RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", "User not found: " + ex.getMessage());
        return "redirect:/login";
    }

    // Handle ProductNotFoundException → redirect to products page
    @ExceptionHandler(ProductNotFoundException.class)
    public String handleProductNotFound(ProductNotFoundException ex,
                                        RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", "Product not found: " + ex.getMessage());
        return "redirect:/user/products";
    }

    // Handle InsufficientInventoryException → redirect to cart page
    @ExceptionHandler(InsufficientInventoryException.class)
    public String handleInsufficientInventory(InsufficientInventoryException ex,
                                              RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", "Insufficient inventory: " + ex.getMessage());
        return "redirect:/user/cart";
    }

    // Generic exception → redirect to home with error
    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex,
                                        RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", "An error occurred: " + ex.getMessage());
        return "redirect:/";
    }
}

