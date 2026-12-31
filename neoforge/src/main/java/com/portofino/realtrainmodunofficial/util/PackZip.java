package com.portofino.realtrainmodunofficial.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnmappableCharacterException;

/** zip を開く */
public final class PackZip {

    public static final Charset SHIFT_JIS = Charset.forName("windows-31j");

    private PackZip() {
    }

    @FunctionalInterface
    public interface Opener {
        InputStream open() throws IOException;
    }

    @FunctionalInterface
    public interface Reader {
        void read(InputStream in, Charset charset) throws Exception;
    }

    public static void readWithFallback(Opener opener, String packName, Reader reader) throws Exception {
        try (InputStream in = opener.open()) {
            reader.read(in, StandardCharsets.UTF_8);
            return;
        } catch (Exception e) {
            if (!isMalformedEntryName(e)) {
                throw e;
            }
        }
        try (InputStream in = opener.open()) {
            reader.read(in, SHIFT_JIS);
        }
    }

    public static boolean isMalformedEntryName(Throwable t) {
        for (Throwable c = t; c != null; c = c.getCause()) {
            if (c instanceof MalformedInputException || c instanceof UnmappableCharacterException) {
                return true;
            }
            if (c.getCause() == c) {
                break;
            }
        }
        return false;
    }
}
