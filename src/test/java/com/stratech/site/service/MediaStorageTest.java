package com.stratech.site.service;

import com.stratech.site.exception.InvalidRequestException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MediaStorageTest {

    @Test
    void readsTheTypeFromTheContent() {
        assertThat(MediaStorage.extensionOf(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0})).isEqualTo("jpg");
        assertThat(MediaStorage.extensionOf("RIFF0000WEBPVP8 ".getBytes(StandardCharsets.US_ASCII))).isEqualTo("webp");
    }

    @Test
    void refusesAnythingElse() {
        byte[] svg = "<svg onload=alert(1)>".getBytes(StandardCharsets.US_ASCII);
        assertThatThrownBy(() -> MediaStorage.extensionOf(svg)).isInstanceOf(InvalidRequestException.class);
    }
}
