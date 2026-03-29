package com.learn.auth_service.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController //Makes the HTTPS response in JSON format
@RequestMapping("auth") //Endpoints get mapped with 'auth'
public class AuthController {
    @Autowired
    AuthService authService; //To call the service layer

    

}
