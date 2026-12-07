package petstore;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static petstore.PetstoreClient.api;
import static petstore.PetstoreClient.await;
import static petstore.PetstoreClient.json;

public class UserTest {
    private final ThreadLocal<Long> userId = new ThreadLocal<>();

    private String username() {
        return TestData.username(userId.get());
    }

    @BeforeMethod
    public void createUser() {
        userId.set(TestData.newId());
        json(TestData.user(userId.get(), "Ivan")).post("/user").then().statusCode(200);
        await(() -> api().get("/user/{name}", username()), 200);
    }

    @AfterMethod(alwaysRun = true)
    public void removeUser() {
        api().delete("/user/{name}", username());
    }

    @Test
    public void addUser() {
        long id = TestData.newId();
        json(TestData.user(id, "Oleg")).post("/user").then().statusCode(200).body("message", equalTo(String.valueOf(id)));
        api().delete("/user/{name}", TestData.username(id));
    }

    @DataProvider(parallel = true)
    public Object[][] batchEndpoints() {
        return new Object[][]{{"createWithArray"}, {"createWithList"}};
    }

    @Test(dataProvider = "batchEndpoints")
    public void createSeveralUsers(String endpoint) {
        long id = TestData.newId();
        json(List.of(TestData.user(id, "Anna"))).post("/user/" + endpoint).then().statusCode(200);
        await(() -> api().get("/user/{name}", TestData.username(id)), 200).then().statusCode(200);
        api().delete("/user/{name}", TestData.username(id));
    }

    @Test
    public void createWithArrayNotArray() {
        json("{\"a\":1}").post("/user/createWithArray").then().statusCode(400);
    }

    @Test
    public void login() {
        api().queryParam("username", username()).queryParam("password", "p123").get("/user/login").then()
                .statusCode(200)
                .body("message", containsString("logged in"));
    }

    @Test
    public void loginWithWrongPassword() {
        api().queryParam("username", TestData.MISSING_USER).queryParam("password", "bad").get("/user/login")
                .then().statusCode(400);
    }

    @Test
    public void logout() {
        api().get("/user/logout").then().statusCode(200).body("message", equalTo("ok"));
    }

    @Test
    public void getUser() {
        await(() -> api().get("/user/{name}", username()), 200).then().statusCode(200).body("firstName", equalTo("Ivan"));
    }

    @Test
    public void updateUser() {
        json(TestData.user(userId.get(), "Petr")).put("/user/{name}", username()).then().statusCode(200);
        await(() -> api().get("/user/{name}", username()), response -> "Petr".equals(response.path("firstName")))
                .then().body("firstName", equalTo("Petr"));
    }

    @Test
    public void deleteUser() {
        await(() -> api().delete("/user/{name}", username()), 200).then().statusCode(200);
        await(() -> api().get("/user/{name}", username()), 404).then().statusCode(404);
    }
}
