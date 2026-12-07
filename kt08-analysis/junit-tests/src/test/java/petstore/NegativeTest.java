package petstore;

import io.restassured.http.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static petstore.PetstoreClient.api;
import static petstore.PetstoreClient.json;

class NegativeTest {

    @ParameterizedTest
    @ValueSource(strings = {"/pet", "/user", "/user/createWithList"})
    void brokenJsonIsRejected(String path) {
        json("oops").post(path).then().statusCode(400);
    }

    @ParameterizedTest
    @CsvSource({"PUT, /pet", "POST, /store/order", "PUT, /user/no_such_user_zz91"})
    void textInsteadOfIdIsRejected(Method method, String path) {
        json("{\"id\":\"abc\"}").request(method, path).then().statusCode(400);
    }

    @ParameterizedTest
    @CsvSource({"/store/inventory", "/user/logout"})
    void wrongMethodIsRejected(String path) {
        api().post(path).then().statusCode(405);
    }

    @ParameterizedTest
    @CsvSource({
            "GET, /pet/987654321987",
            "DELETE, /pet/987654321987",
            "GET, /store/order/987654321987",
            "DELETE, /store/order/987654321987",
            "GET, /user/no_such_user_zz91",
            "DELETE, /user/no_such_user_zz91"
    })
    void missingResourceGivesNotFound(Method method, String path) {
        api().request(method, path).then().statusCode(404);
    }
}
