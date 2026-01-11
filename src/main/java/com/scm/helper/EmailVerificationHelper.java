package com.scm.helper;

public class EmailVerificationHelper {


    public static String getLinkForEmailVerification (String emailToken) {

        return "http://localhost:8080/auth/verify-email?token=" + emailToken;
    }


}
