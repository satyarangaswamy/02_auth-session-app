package com.rocky.service;

import java.util.UUID;

public class AccessTokenService {

    public String generateToken(){
        return UUID.randomUUID().toString();
    }

}
