package com.yethi.tenjin.tasks.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@Setter
@Getter
public class ErrorResponse {
    private HttpStatus status;
    private String message = "Your request could not be processed at this time. Please contact Support";
}
