package com.spring.ai.bot.ai.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostDto {

    private String userId;

    private Long id;

    private String title;

    private String content;

    private String location;

    private Boolean anonymous = false;

    private Integer likeCount = 0;

    private Integer commentCount = 0;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


}

