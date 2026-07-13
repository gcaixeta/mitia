package com.mitia.web.dto;

import java.util.List;

public record ChatDoneEvent(MessageDto message, List<LogbookEntryDto> logbookEntries) {
}
