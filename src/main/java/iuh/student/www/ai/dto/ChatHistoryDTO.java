package iuh.student.www.ai.dto;

import lombok.*;


@Builder
public record ChatHistoryDTO(String role, String content) {}