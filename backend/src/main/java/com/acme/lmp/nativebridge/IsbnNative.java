package com.acme.lmp.nativebridge;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class IsbnNative {

    static {
        try {
            System.loadLibrary("isbn");
        } catch (UnsatisfiedLinkError e) {
            log.error("Failed to load native isbn library. Ensure it is built and on java.library.path", e);
        }
    }

    public static native boolean validateIsbn10(String isbn);
    public static native boolean validateIsbn13(String isbn);
    public static native String decodeEAN13(String ean);
}
