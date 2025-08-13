package com.studhelp.StudToSELL.dto.request;

public class VerifyOtpRequest {
    private String otpCode;
    private String email;

    public String getEmail() {return email;}

    public void setEmail(String email) {this.email = email;}


    public String getOtpCode() {return otpCode;}

    public void setOtpCode(String otpCode) {this.otpCode = otpCode;}
    }
