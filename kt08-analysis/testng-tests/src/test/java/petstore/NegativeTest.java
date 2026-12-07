package petstore;

import io.restassured.http.Method;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static petstore.PetstoreClient.api;
import static petstore.PetstoreClient.json;

public class NegativeTest {

    @DataProvider(parallel = true)
    public Object[][] jsonPaths() {
        return new Object[][]{{"/pet"}, {"/user"}, {"/user/createWithList"}};
    }

    @Test(dataProvider = "jsonPaths")
    public void brokenJsonIsRejected(String path) {
        json("oops").post(path).then().statusCode(400);
    }

    @DataProvider(parallel = true)
    public Object[][] idRequests() {
        return new Object[][]{
                {Method.PUT, "/pet"},
                {Method.POST, "/store/order"},
                {Method.PUT, "/user/no_such_user_zz91"}
        };
    }

    @Test(dataProvider = "idRequests")
    public void textInsteadOfIdIsRejected(Method method, String path) {
        json("{\"id\":\"abc\"}").request(method, path).then().statusCode(400);
    }

    @DataProvider(parallel = true)
    public Object[][] readOnlyPaths() {
        return new Object[][]{{"/store/inventory"}, {"/user/logout"}};
    }

    @Test(dataProvider = "readOnlyPaths")
    public void wrongMethodIsRejected(String path) {
        api().post(path).then().statusCode(405);
    }

    @DataProvider(parallel = true)
    public Object[][] missingResources() {
        return new Object[][]{
                {Method.GET, "/pet/987654321987"},
                {Method.DELETE, "/pet/987654321987"},
                {Method.GET, "/store/order/987654321987"},
                {Method.DELETE, "/store/order/987654321987"},
                {Method.GET, "/user/no_such_user_zz91"},
                {Method.DELETE, "/user/no_such_user_zz91"}
        };
    }

    @Test(dataProvider = "missingResources")
    public void missingResourceGivesNotFound(Method method, String path) {
        api().request(method, path).then().statusCode(404);
    }
}
