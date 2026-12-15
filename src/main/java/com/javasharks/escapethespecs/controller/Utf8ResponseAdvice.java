package com.javasharks.escapethespecs.controller;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.nio.charset.StandardCharsets;

/**
 * Declara {@code charset=UTF-8} en las respuestas JSON y Problem Details. El JSON ya se escribe en
 * UTF-8, pero sin el parámetro algunos clientes (por ejemplo Windows PowerShell 5.1) decodifican
 * los acentos de los mensajes en español como ISO-8859-1 (CLR-015).
 */
@RestControllerAdvice
public class Utf8ResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        boolean json = MediaType.APPLICATION_JSON.isCompatibleWith(selectedContentType)
                || (selectedContentType.getSubtype() != null && selectedContentType.getSubtype().endsWith("+json"));
        if (json && selectedContentType.getCharset() == null) {
            response.getHeaders().setContentType(new MediaType(selectedContentType, StandardCharsets.UTF_8));
        }
        return body;
    }
}
