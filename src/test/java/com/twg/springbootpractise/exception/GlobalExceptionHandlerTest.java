
package com.twg.springbootpractise.exception;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    @Test
    void testHandleDepartmentException() {

        DepartmentHasEmployeesException exception =
                new DepartmentHasEmployeesException(
                        "Cannot delete department because employees exist"
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleDepartmentException(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(
                "Cannot delete department because employees exist",
                response.getBody().get("error")
        );
    }

    @Test
    void testHandleNotFound() {

        EmployeeNotFoundException exception =
                new EmployeeNotFoundException("Employee not found");

        ResponseEntity<Map<String, String>> response =
                handler.handleNotFound(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(
                "Employee not found",
                response.getBody().get("message")
        );
    }

    @Test
    void testHandleDepartmentNotFound() {

        DepartmentNotFoundException exception =
                new DepartmentNotFoundException("Department not found");

        ResponseEntity<Map<String, String>> response =
                handler.handleDepartmentNotFound(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(
                "Department not found",
                response.getBody().get("error")
        );
    }

    @Test
    void testHandleValidation() throws Exception {

        BindingResult bindingResult = mock(BindingResult.class);

        FieldError fieldError = new FieldError(
                "employeeRequestDTO",
                "name",
                "Name is required"
        );

        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(fieldError));

        MethodParameter parameter = new MethodParameter(
                GlobalExceptionHandlerTest.class
                        .getDeclaredMethod("dummy", String.class),
                0
        );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(parameter, bindingResult);

        ResponseEntity<Map<String, String>> response =
                handler.handleValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(
                "Name is required",
                response.getBody().get("message")
        );

        verify(bindingResult, times(1)).getFieldErrors();
        verifyNoMoreInteractions(bindingResult);
    }

    private void dummy(String value) {
        // Used only to create MethodParameter for the test.
    }
}
