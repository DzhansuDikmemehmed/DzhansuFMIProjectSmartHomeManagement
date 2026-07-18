package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.handler;

import org.fmi.SmartHomeDeviceManagementSystem.services.dto.error.ErrorResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.error.FieldErrorDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.error.ValidationErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ResponseStatus(NOT_FOUND)
    @ExceptionHandler(DeviceGroupNotFoundException.class)
    public ErrorResponseDTO handleDeviceGroupNotFoundException(DeviceGroupNotFoundException deviceGroupNotFoundException,
                                                               HttpServletRequest httpServletRequest) {
        return createErrorResponse(NOT_FOUND, deviceGroupNotFoundException, httpServletRequest);
    }

    @ResponseStatus(NOT_FOUND)
    @ExceptionHandler(DeviceNotFoundException.class)
    public ErrorResponseDTO handleDeviceNotFoundException(DeviceNotFoundException deviceNotFoundException,
                                                          HttpServletRequest httpServletRequest) {
        return createErrorResponse(NOT_FOUND, deviceNotFoundException, httpServletRequest);
    }

    @ResponseStatus(NOT_FOUND)
    @ExceptionHandler(FirmwareNotFoundException.class)
    public ErrorResponseDTO handleFirmwareNotFoundException(FirmwareNotFoundException firmwareNotFoundException,
                                                            HttpServletRequest httpServletRequest) {
        return createErrorResponse(NOT_FOUND, firmwareNotFoundException, httpServletRequest);
    }

    @ResponseStatus(NOT_FOUND)
    @ExceptionHandler(LocationNotFoundException.class)
    public ErrorResponseDTO handleLocationNotFoundException(LocationNotFoundException locationNotFoundException,
                                                            HttpServletRequest httpServletRequest) {
        return createErrorResponse(NOT_FOUND, locationNotFoundException, httpServletRequest);
    }

    @ResponseStatus(NOT_FOUND)
    @ExceptionHandler(RuleNotFoundException.class)
    public ErrorResponseDTO handleRuleNotFoundException(RuleNotFoundException ruleNotFoundException,
                                                        HttpServletRequest httpServletRequest) {
        return createErrorResponse(NOT_FOUND, ruleNotFoundException, httpServletRequest);
    }

    @ResponseStatus(CONFLICT)
    @ExceptionHandler(DuplicateDeviceException.class)
    public ErrorResponseDTO handleDuplicateDeviceException(DuplicateDeviceException duplicateDeviceException,
                                                           HttpServletRequest httpServletRequest) {
        return createErrorResponse(CONFLICT, duplicateDeviceException, httpServletRequest);
    }

    @ResponseStatus(BAD_REQUEST)
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ErrorResponseDTO handleEmailAlreadyExistException(EmailAlreadyExistsException exception,
                                                             HttpServletRequest httpServletRequest) {
        return createErrorResponse(BAD_REQUEST, exception, httpServletRequest);
    }

    @ResponseStatus(BAD_REQUEST)
    @ExceptionHandler(InvalidDeviceStatusException.class)
    public ErrorResponseDTO handleInvalidDeviceStatusException(InvalidDeviceStatusException invalidDeviceStatusException,
                                                               HttpServletRequest httpServletRequest) {
        return createErrorResponse(BAD_REQUEST, invalidDeviceStatusException, httpServletRequest);
    }

    @ResponseStatus(BAD_REQUEST)
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ErrorResponseDTO handleInvalidRefreshTokenException(InvalidRefreshTokenException invalidRefreshTokenException,
                                                               HttpServletRequest httpServletRequest) {
        return createErrorResponse(BAD_REQUEST, invalidRefreshTokenException, httpServletRequest);
    }

    @ResponseStatus(BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ValidationErrorResponseDTO handleMethodArgumentNotFoundException(MethodArgumentNotValidException methodArgumentNotValidException,
                                                                            HttpServletRequest httpServletRequest) {
        List<FieldErrorDTO> fieldErrors = methodArgumentNotValidException.getBindingResult()
                .getFieldErrors().stream()
                .map(error -> new FieldErrorDTO(error.getField(), error.getDefaultMessage()))
                .toList();
        return createValidationErrorResponse(BAD_REQUEST, methodArgumentNotValidException,
                httpServletRequest, fieldErrors);
    }

    @ResponseStatus(BAD_REQUEST)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ErrorResponseDTO handleDataIntegrityViolationException(DataIntegrityViolationException dataIntegrityViolationException,
                                                                  HttpServletRequest httpServletRequest) {
        return createErrorResponse(BAD_REQUEST, dataIntegrityViolationException, httpServletRequest);
    }

    @ResponseStatus(NOT_FOUND)
    @ExceptionHandler(UserRoleNotFoundException.class)
    public ErrorResponseDTO handleUserRoleNotFoundException(UserRoleNotFoundException userRoleNotFoundException,
                                                            HttpServletRequest httpServletRequest) {
        return createErrorResponse(NOT_FOUND, userRoleNotFoundException, httpServletRequest);
    }

    @ResponseStatus(BAD_REQUEST)
    @ExceptionHandler(PasswordNotMatchException.class)
    public ErrorResponseDTO handlePasswordNotMatchException(PasswordNotMatchException passwordNotMatchException,
                                                            HttpServletRequest httpServletRequest) {
        return createErrorResponse(BAD_REQUEST, passwordNotMatchException, httpServletRequest);
    }

    @ResponseStatus(UNAUTHORIZED)
    @ExceptionHandler(BadCredentialsException.class)
    public ErrorResponseDTO handleBadCredentialException(BadCredentialsException badCredentialsException,
                                                   HttpServletRequest httpServletRequest) {
        return createErrorResponse(UNAUTHORIZED, badCredentialsException, httpServletRequest);
    }

    @ResponseStatus(NOT_FOUND)
    @ExceptionHandler(UsernameNotFoundException.class)
    public ErrorResponseDTO handleUsernameNotFoundException(UsernameNotFoundException usernameNotFoundException,
                                                            HttpServletRequest httpServletRequest) {
        return createErrorResponse(NOT_FOUND, usernameNotFoundException, httpServletRequest);
    }

    private ErrorResponseDTO createErrorResponse(HttpStatus status, Exception exception,
                                                 HttpServletRequest httpServletRequest) {
        return new ErrorResponseDTO(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                exception.getMessage(),
                httpServletRequest.getRequestURI()
        );
    }

    private ValidationErrorResponseDTO createValidationErrorResponse(HttpStatus status, Exception exception,
                                                                     HttpServletRequest httpServletRequest,
                                                                     List<FieldErrorDTO> fieldErrors) {
        return new ValidationErrorResponseDTO(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                exception.getMessage(),
                httpServletRequest.getRequestURI(),
                fieldErrors
        );
    }
}
