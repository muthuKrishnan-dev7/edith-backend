package com.backend.Exception.Handler;

import com.backend.Exception.Custom.Common.InvalidCredentialsException;
import com.backend.Exception.Custom.Order.OrderAlreadyPaidException;
import com.backend.Exception.Custom.Order.OrderNotFoundException;
import com.backend.Exception.Custom.Product.*;
import com.backend.Exception.Custom.Seller.EmailAlreadyExistsException;
import com.backend.Exception.Custom.Seller.PhoneAlreadyExistsException;
import com.backend.Exception.Custom.Store.*;
import com.backend.Exception.Custom.User.InvalidOtpException;
import com.backend.Exception.Custom.User.SessionExpiredException;
import com.backend.Exception.Custom.User.UserAlreadyExistsException;
import com.backend.Exception.Custom.User.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({
//            =================== Store Exceptions ===================
            StoreNotFoundException.class,
//            =================== User Exceptions ===================
            UserNotFoundException.class,
//            =================== Product Exceptions ===================
            ProductNotFoundException.class,
            ProductVariantNotFoundException.class,
            CategoryNotFoundException.class,
            SubCategoryNotFoundException.class,
            AttributeTypeNotFoundException.class,
            AttributeValueNotFoundException.class,
            GenderNotFoundException.class,
            FeatureNotFoundException.class,
            MaterialNotFoundException.class,
            ColorNotFoundException.class,
            ImageNotFoundException.class,
//            =================== Order Exceptions ===================
            OrderNotFoundException.class,
            StorePaymentNotFound.class,
            StoreBrandingNotFoundException.class,
            StoreProfileNotFoundException.class,
            StoreCommerceNotFoundException.class,
            StorePolicyNotFoundException.class,

    })
    public ResponseEntity<String> handleNotFound(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    @ExceptionHandler({
//            =================== Seller Exceptions ===================
            EmailAlreadyExistsException.class,
            PhoneAlreadyExistsException.class,
    })
    public ResponseEntity<String> handleAlreadyExists(RuntimeException ex){
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

//  =================== For Login purpose "Don't tell the user which part was wrong" ===================
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCredentials(InvalidCredentialsException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid email/phone or password"));
    }

    @ExceptionHandler(StoreInactiveException.class)
    public ResponseEntity<String> handleStoreInactive(StoreInactiveException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ex.getMessage());
    }

    @ExceptionHandler(StoreInMaintenanceException.class)
    public ResponseEntity<String> handleStoreInMaintenance(StoreInMaintenanceException ex){
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ex.getMessage());
    }

    @ExceptionHandler(OrderAlreadyPaidException.class)
    public ResponseEntity<String> handleConflict(OrderAlreadyPaidException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(InvalidOtpException.class)
    public ResponseEntity<Map<String, String>> invalidOtp(InvalidOtpException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(SessionExpiredException.class)
    public ResponseEntity<Map<String, String>> sessionExpired(SessionExpiredException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("code", "SESSION_EXPIRED", "message", e.getMessage()));
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<Map<String, String>> handleExists(UserAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", ex.getMessage()));
    }

}
