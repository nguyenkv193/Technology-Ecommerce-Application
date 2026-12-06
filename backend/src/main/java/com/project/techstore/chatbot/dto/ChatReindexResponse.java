package com.project.techstore.chatbot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatReindexResponse {

    private int totalActiveProducts;
    private int embeddedUpdated;
    private int skippedUnchanged;
    private int failedCount;
}
