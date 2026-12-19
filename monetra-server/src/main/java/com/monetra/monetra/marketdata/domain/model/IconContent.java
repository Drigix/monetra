package com.monetra.monetra.marketdata.domain.model;

import com.monetra.monetra.marketdata.domain.exception.InstrumentIconInvalidException;

import java.util.Arrays;
import java.util.Objects;

/**
 * Uploaded icon file (a company logo): PNG, JPEG or WEBP, at most {@value #MAX_BYTES} bytes.
 */
public final class IconContent {

    public static final int MAX_BYTES = 256 * 1024;

    private final byte[] bytes;
    private final IconContentType contentType;

    private IconContent(byte[] bytes, IconContentType contentType) {
        this.bytes = bytes;
        this.contentType = contentType;
    }

    /**
     * Validates an uploaded file and detects its type from the file signature.
     */
    public static IconContent of(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new InstrumentIconInvalidException("instrument.icon.empty", "Icon file must not be empty");
        }
        if (bytes.length > MAX_BYTES) {
            throw new InstrumentIconInvalidException("instrument.icon.too-large",
                    "Icon file must have at most " + MAX_BYTES / 1024 + " KB");
        }
        IconContentType type = IconContentType.detect(bytes)
                .orElseThrow(() -> new InstrumentIconInvalidException("instrument.icon.type",
                        "Icon must be a PNG, JPEG or WEBP image"));
        return new IconContent(bytes.clone(), type);
    }

    /**
     * Rebuilds a stored icon, e.g. from persistence. Does not validate again.
     */
    public static IconContent restore(byte[] bytes, IconContentType contentType) {
        return new IconContent(Objects.requireNonNull(bytes, "bytes").clone(),
                Objects.requireNonNull(contentType, "contentType"));
    }

    public byte[] bytes() {
        return bytes.clone();
    }

    public IconContentType contentType() {
        return contentType;
    }

    public int size() {
        return bytes.length;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof IconContent other && contentType == other.contentType && Arrays.equals(bytes, other.bytes);
    }

    @Override
    public int hashCode() {
        return 31 * Arrays.hashCode(bytes) + contentType.hashCode();
    }

    @Override
    public String toString() {
        return "IconContent[" + contentType + ", " + bytes.length + " bytes]";
    }
}
