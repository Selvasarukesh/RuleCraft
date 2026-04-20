package com.ruleengine.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class TemplateProcessor {

    private final ObjectMapper objectMapper;

    @SuppressWarnings("unchecked")
    public Map<String, Object> process(Map<String, Object> template, Map<String, Object> facts) {
        if (template == null) return new HashMap<>();
        try {
            String json = objectMapper.writeValueAsString(template);
            json = substituteVariables(json, facts);
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            log.error("Error processing template: {}", e.getMessage());
            return template;
        }
    }

    private String substituteVariables(String json, Map<String, Object> facts) {
        // Substitute fact values
        for (Map.Entry<String, Object> entry : facts.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            json = json.replace(placeholder, escapeJson(value));
        }

        // Built-in variables
        json = json.replace("{{TODAY}}", LocalDate.now().toString());
        json = json.replace("{{NOW}}", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        json = json.replace("{{TIMESTAMP}}", String.valueOf(System.currentTimeMillis()));

        return json;
    }

    private String escapeJson(String value) {
        return value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }
}
