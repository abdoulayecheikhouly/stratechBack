package com.stratech.site.service;

import com.stratech.site.config.StratechProperties;
import com.stratech.site.exception.InvalidRequestException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** Enregistre les photos sur disque, sous un nom généré : le nom d'origine n'est jamais utilisé. */
@Service
public class MediaStorage {

    private final Path directory;

    public MediaStorage(StratechProperties properties) {
        this.directory = properties.media().directory().toAbsolutePath().normalize();
    }

    public String store(MultipartFile file) {
        try {
            byte[] bytes = file.getBytes();
            String name = UUID.randomUUID() + "." + extensionOf(bytes);
            Files.createDirectories(directory);
            Files.write(directory.resolve(name), bytes);
            return "/media/" + name;
        } catch (IOException exception) {
            throw new UncheckedIOException("Photo non enregistrée", exception);
        }
    }

    /** Le type est lu dans le contenu, pas dans l'extension ni dans l'en-tête envoyé par le navigateur. */
    static String extensionOf(byte[] bytes) {
        if (startsWith(bytes, 0, 0xFF, 0xD8, 0xFF)) {
            return "jpg";
        }
        if (startsWith(bytes, 0, 0x89, 'P', 'N', 'G')) {
            return "png";
        }
        if (bytes.length > 12 && "RIFF".equals(ascii(bytes, 0)) && "WEBP".equals(ascii(bytes, 8))) {
            return "webp";
        }
        throw new InvalidRequestException("Choisissez une image JPEG, PNG ou WebP.");
    }

    private static boolean startsWith(byte[] bytes, int offset, int... signature) {
        if (bytes.length < offset + signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((bytes[offset + i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }

    private static String ascii(byte[] bytes, int offset) {
        return new String(bytes, offset, 4, StandardCharsets.US_ASCII);
    }
}
