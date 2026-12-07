package petstore;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static petstore.PetstoreClient.api;
import static petstore.PetstoreClient.await;
import static petstore.PetstoreClient.json;

class UserTest {
    private long userId;
    private String username;

    @BeforeEach
    void createUser() {
        userId = TestData.newId();
        username = TestData.username(userId);
        json(TestData.user(userId, "Ivan")).post("/user").then().statusCode(200);
        await(() -> api().get("/user/{name}", username), 200);
    }

    @AfterEach
    void removeUser() {
        api().delete("/user/{name}", username);
    }

    @Test
    void addUser() {
        long id = TestData.newId();
        json(TestData.user(id, "Oleg")).post("/user").then().statusCode(200).body("message", equalTo(String.valueOf(id)));
        api().delete("/user/{name}", TestData.username(id));
    }

    @ParameterizedTest
    @ValueSource(strings = {"createWithArray", "createWithList"})
    void createSeveralUsers(String endpoint) {
        long id = TestData.newId();
        json(List.of(TestData.user(id, "Anna"))).post("/user/" + endpoint).then().statusCode(200);
        await(() -> api().get("/user/{name}", TestData.username(id)), 200).then().statusCode(200);
        api().delete("/user/{name}", TestData.username(id));
    }

    @Test
    void createWithArrayNotArray() {
        json("{\"a\":1}").post("/user/createWithArray").then().statusCode(400);
    }

    @Test
    void login() {
        api().queryParam("username", username).queryParam("password", "p123").get("/user/login").then()
                .statusCode(200)
                .body("message", containsString("logged in"));
    }

    @Test
    void loginWithWrongPassword() {
        api().queryParam("username", TestData.MISSING_USER).queryParam("password", "bad").get("/user/login")
                .then().statusCode(400);
    }

    @Test
    void logout() {
        api().get("/user/logout").then().statusCode(200).body("message", equalTo("ok"));
    }

    @Test
    void getUser() {
        await(() -> api().get("/user/{name}", username), 200).then().statusCode(200).body("firstName", equalTo("Ivan"));
    }

    @Test
    void updateUser() {
        json(TestData.user(userId, "Petr")).put("/user/{name}", username).then().statusCode(200);
        await(() -> api().get("/user/{name}", username), response -> "Petr".equals(response.path("firstName")))
                .then().body("firstName", equalTo("Petr"));
    }

    @Test
    void deleteUser() {
        await(() -> api().delete("/user/{name}", username), 200).then().statusCode(200);
        await(() -> api().get("/user/{name}", username), 404).then().statusCode(404);
    }
}
