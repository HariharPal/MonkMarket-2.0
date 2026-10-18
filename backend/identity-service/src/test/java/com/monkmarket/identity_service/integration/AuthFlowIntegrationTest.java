package com.monkmarket.identity_service.integration;

import com.jayway.jsonpath.JsonPath;
import org.hibernate.validator.internal.constraintvalidators.bv.EmailValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.RequestEntity.post;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class AuthFlowIntegrationTest {
    private static final String PASSWORD = "Monkmarket321@";


    @Value("${local.server.port}")
    int port;

    @Value("${spring.datasource.url}")
    String dbUrl;

    @Autowired
    JdbcTemplate jdbc;

    private static final HttpClient http = HttpClient.newHttpClient();
    private EmailValidator emailValidator;

    @BeforeEach
    void checkTestDBOrNot(){
        assertTrue(dbUrl.contains("_test"), "Refuse to run: Invalid database URL. Datasource is not test database --> " + dbUrl);
    }

    @Test
    void register_createsCustomerUser_withHashedPassword_neverReturnTheHash() throws Exception{
        String email = generateEmail();

        HttpResponse<String> res = post("/api/v1/auth/register", registerJson(email, PASSWORD));

        assertEquals(201, res.statusCode());
        assertEquals(email, JsonPath.read(res.body(), "$.data.email"));
        assertFalse(res.body().toLowerCase().contains("password"), "response must not contain any password information about user");

        String hash = jdbc.queryForObject("select a.password_hash from auth_identifiers a join users u on u.user_id = a.user_id " +
                "where u.email=? and a.provider='LOCAL'", String.class, email);
        assertNotNull(hash);
        assertNotEquals(PASSWORD, hash);
        assertTrue(hash.startsWith("{bcrypt}"));

        List<String> roles = jdbc.queryForList("select r.role_name from user_roles ur join role r on r.role_id=ur.role_id " +
                "join users u on u.user_id=ur.user_id where u.email=?", String.class, email);

        assertEquals(List.of("CUSTOMER"), roles);
    }

    @Test
    void register_duplicateEmailDifferentCaseRejection_mustBe409() throws Exception{
        String email = generateEmail();
        assertEquals(201, post("/api/v1/auth/register", registerJson(email, PASSWORD)).statusCode());
        assertEquals(409, post("/api/v1/auth/register", registerJson(email.toUpperCase(), PASSWORD)).statusCode());
    }

    @Test
    void register_withInvalidInputs_mustBe400WithFieldErrors() throws Exception{
        HttpResponse<String> res = post("/api/v1/auth/register", registerJson("fake-mail", "123"));
        assertEquals(400, res.statusCode());
        assertNotNull(JsonPath.read(res.body(), "$.metadata.email"));
        assertNotNull(JsonPath.read(res.body(), "$.metadata.password"));
    }

    @Test
    void login_withCorrectPassword_mustBeAccessAndRefreshToken() throws Exception{
        String email = registerNewUser();

        HttpResponse<String> res = post("/api/v1/auth/login", loginJson(email, PASSWORD));

        assertEquals(200, res.statusCode());
        String access = JsonPath.read(res.body(), "$.data.accessToken");
        assertEquals(3, access.split("\\.").length, "access token should be JWT");
        assertFalse(((String) JsonPath.read(res.body(), "$.data.refreshToken")).isBlank());
        assertEquals(900, ((Number) JsonPath.read(res.body(), "$.data.expiresIn")).intValue());
    }

    @Test
    void login_wrongPassword_andUnknownEmail_mustBeSameGenericError() throws Exception{
        String email = registerNewUser();
        HttpResponse<String> wrongPassword = post("/api/v1/auth/login", loginJson(email, "WRONGPASSWORD321@"));
        HttpResponse<String> unknownEmail = post("/api/v1/auth/login", loginJson(generateEmail(), PASSWORD));

        assertEquals(401, wrongPassword.statusCode());
        assertEquals(401, unknownEmail.statusCode());

        assertEquals((String) JsonPath.read(wrongPassword.body(), "$.message"), JsonPath.read(unknownEmail.body(), "$.message"),
                "must not reveal whether the account exists");
    }

    @Test
    void login_suspendedAccount_isForbidden() throws Exception{
        String email = registerNewUser();
        jdbc.update("update users set status='SUSPENDED' where email=?", email);
        assertEquals(403, post("/api/v1/auth/login", loginJson(email, PASSWORD)).statusCode());
    }

    @Test
    void refresh_rotateTheToken_andReuseTheOldOneRevokesTheWholeFamily() throws Exception{
        String email = registerNewUser();
        String first = loginAndGetRefresh(email);

        HttpResponse<String> rotated = post("/api/v1/auth/refresh", refreshJson(first));
        assertEquals(200, rotated.statusCode());
        String second = JsonPath.read(rotated.body(), "$.data.refreshToken");
        assertNotEquals(first, second);


        assertEquals(401, post("/api/v1/auth/refresh", refreshJson(first)).statusCode());
        assertEquals(401, post("/api/v1/auth/refresh", refreshJson(second)).statusCode());

    }

    @Test
    void logout_revokingRefreshToken() throws Exception{
        String email = registerNewUser();
        String refresh = loginAndGetRefresh(email);

        assertEquals(200, post("/api/v1/auth/logout", refreshJson(refresh)).statusCode());
        assertEquals(401, post("/api/v1/auth/refresh", refreshJson(refresh)).statusCode());

    }

    @Test
    void endpointsRequiredAuthentication() throws Exception{
        HttpResponse<String> res = http.send(HttpRequest.newBuilder(uri("/api/v1/users/me")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(401, res.statusCode());
    }

    private HttpResponse<String>  post(String path, String json) throws Exception {
        return http.send(HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }



    private URI uri(String path){
        return URI.create("http://localhost:" + port + path);
    }

    private static String generateEmail(){
        return "dc-" + UUID.randomUUID().toString() + "@test.monkmarket.dev";
    }

    private static String registerJson(String e, String p){
        return "{\"email\":\"%s\",\"password\":\"%s\",\"firstName\":\"Test\",\"lastName\":\"User\"}".formatted(e, p);
    }
    private static String loginJson(String e, String p){
        return "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(e, p);
    }

    private String registerNewUser() throws Exception{
        String email = generateEmail();
       assertEquals(201, post("/api/v1/auth/register", registerJson(email, PASSWORD)).statusCode());
        return email;
    }

    private String loginAndGetRefresh(String email) throws Exception{
        HttpResponse<String> res = post("/api/v1/auth/login", loginJson(email, PASSWORD));
        assertEquals(200, res.statusCode());
        return JsonPath.read(res.body(), "$.data.refreshToken");
    }

    private static String refreshJson(String t) {
        return "{\"refreshToken\":\"%s\"}".formatted(t);
    }


}
