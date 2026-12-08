package uz.demo.rag;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiExceptionHandlerTest {

    @Test
    void mapsValidationErrorsToBadRequestWithMessage() {
        var response = new ApiExceptionHandler()
                .handleIllegalArgument(new IllegalArgumentException("question is required"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("question is required", response.getBody().get("error"));
    }
}
