package com.mitia.service;

/** Shape of one entry inside a Mitia reply's {@code <logbook>} block. */
record LogbookNote(String original, String corrected, String explanation) {
}
