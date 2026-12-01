package com.portofino.realtrainmodunofficial.util;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnmappableCharacterException;

/** model (zip) */
public final class PackZip {

    /** Windows file zip */
    public static final Charset SHIFT_JIS = Charset.forName("windows-31j");

    private PackZip() {
    }

    /** zip (filepath / ) */
    @FunctionalInterface
    public interface Opener {
        InputStream open() throws IOException;
    }

    /** zip processing */
    @FunctionalInterface
    public interface Reader {
        void read(InputStream in, Charset charset) throws Exception;
    }

    /** UTF-8 Shift-JIS */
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

    /** exception zip decode */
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
