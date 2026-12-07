package petstore;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;
import static petstore.PetstoreClient.api;
import static petstore.PetstoreClient.await;
import static petstore.PetstoreClient.json;

public class StoreTest {
    private final ThreadLocal<Long> orderId = new ThreadLocal<>();

    @BeforeMethod
    public void createOrder() {
        orderId.set(TestData.newId());
        json(TestData.order(orderId.get())).post("/store/order").then().statusCode(200);
        await(() -> api().get("/store/order/{id}", orderId.get()), 200);
    }

    @AfterMethod(alwaysRun = true)
    public void removeOrder() {
        api().delete("/store/order/{id}", orderId.get());
    }

    @Test
    public void inventory() {
        api().get("/store/inventory").then().statusCode(200);
    }

    @Test
    public void placeOrder() {
        long id = TestData.newId();
        json(TestData.order(id)).post("/store/order").then().statusCode(200).body("status", equalTo("placed"));
        api().delete("/store/order/{id}", id);
    }

    @Test
    public void getOrder() {
        await(() -> api().get("/store/order/{id}", orderId.get()), 200).then().statusCode(200).body("petId", equalTo(1));
    }

    @Test
    public void deleteOrder() {
        await(() -> api().delete("/store/order/{id}", orderId.get()), 200).then().statusCode(200);
        await(() -> api().get("/store/order/{id}", orderId.get()), 404).then().statusCode(404);
    }
}
