/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.common.utils;

/** Answer of the web API which gives the signature of the resource pack. The names of the fields are those of the JSON. */
public class PackSignature {
    private Signature d;
    private int code;

    /**
     * Create an answer.
     *
     * @param d signature
     * @param code HTTP code
     */
    public PackSignature(Signature d, int code) {
        this.d = d;
        this.code = code;
    }

    /** {@return the signature} */
    public Signature getD() {
        return d;
    }

    /** {@return the HTTP code} */
    public int getCode() {
        return code;
    }

    /** Signature of the resource pack. */
    public static class Signature {
        private String signature;
        private String version;

        /**
         * Create a signature.
         *
         * @param signature SHA-1 of the file, in hexadecimal
         * @param version version of the pack
         */
        public Signature(String signature, String version) {
            this.signature = signature;
            this.version = version;
        }

        /** {@return the SHA-1 of the file, in hexadecimal} */
        public String getSignature() {
            return signature;
        }

        /** {@return the version of the pack} */
        public String getVersion() {
            return version;
        }

        /**
         * Change the signature.
         *
         * @param signature SHA-1 of the file, in hexadecimal
         */
        public void setSignature(String signature) {
            this.signature = signature;
        }

        /**
         * Change the version.
         *
         * @param version version of the pack
         */
        public void setVersion(String version) {
            this.version = version;
        }
    }
}
