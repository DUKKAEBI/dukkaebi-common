package com.ducami.common.security.servlet;

import com.ducami.common.core.exception.CommonStatusCode;
import com.ducami.common.core.response.BaseResponse;
import com.ducami.common.core.response.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import tools.jackson.databind.json.JsonMapper;

@RequiredArgsConstructor
public class ServletSecurityErrors {

    private final JsonMapper mapper;

    public void unauthorized(HttpServletResponse response) throws IOException {
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        write(response, CommonStatusCode.UNAUTHORIZED);
    }

    public void forbidden(HttpServletResponse response) throws IOException {
        write(response, CommonStatusCode.FORBIDDEN);
    }

    private void write(HttpServletResponse response, CommonStatusCode code) throws IOException {
        response.setStatus(code.getStatus());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        var body = new BaseResponse<>(new ErrorResponse(code));
        response.getOutputStream().write(mapper.writeValueAsBytes(body));
    }
}
