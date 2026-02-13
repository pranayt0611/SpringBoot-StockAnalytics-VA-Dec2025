package io.endeavour.stocks.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * This Class Connects to Login EndPoint of the Calculation API
 */
@Service
public class LoginService {


    private static final Logger LOGGER = LoggerFactory.getLogger(LoginService.class);
    private String loginEndPointURL;
    private RestTemplate restTemplate;

    public LoginService(@Value("${client.stock-calculations.url}") String baseURL,
                        @Value("${client.login.username}") String username,
                        @Value("${client.login.password}") String password) {

        LOGGER.info("Parameters needed by Login Service are BaseURL: {}, username: {}", baseURL, username);
        loginEndPointURL = baseURL + "/login";

        restTemplate = new RestTemplate(); //Rest Template is like JDBC Template, But to fire RestAPI Calls.

        //This Interceptor adds the Basic Authorization Header to http request to every call made by the restTemplate Object.
        restTemplate.getInterceptors().add(new BasicAuthenticationInterceptor(username, password));

    }

    /**
     * Method that fires API Call to the Login endPoint of the Calculations API.
     * @return
     */

    public String getBearerResponseToken(){
        ResponseEntity<String> response = restTemplate.exchange(loginEndPointURL, HttpMethod.POST, null, String.class);
        String bearerToken = response.getBody();
        LOGGER.info("Login Endpoint sent back a Token {}", bearerToken);
        return bearerToken;
    }
}
