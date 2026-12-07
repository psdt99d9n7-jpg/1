package petstore;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.equalTo;
import static petstore.PetstoreClient.api;
import static petstore.PetstoreClient.await;
import static petstore.PetstoreClient.json;

class StoreTest {
    private long orderId;

    @BeforeEach
    void createOrder() {
        orderId = TestData.newId();
        json(TestData.order(orderId)).post("/store/order").then().statusCode(200);
        await(() -> api().get("/store/order/{id}", orderId), 200);
    }

    @AfterEach
    void removeOrder() {
        api().delete("/store/order/{id}", orderId);
    }

    @Test
    void inventory() {
        api().get("/store/inventory").then().statusCode(200);
    }

    @Test
    void placeOrder() {
        long id = TestData.newId();
        json(TestData.order(id)).post("/store/order").then().statusCode(200).body("status", equalTo("placed"));
        api().delete("/store/order/{id}", id);
    }

    @Test
    void getOrder() {
        await(() -> api().get("/store/order/{id}", orderId), 200).then().statusCode(200).body("petId", equalTo(1));
    }

    @Test
    void deleteOrder() {
        await(() -> api().delete("/store/order/{id}", orderId), 200).then().statusCode(200);
        await(() -> api().get("/store/order/{id}", orderId), 404).then().statusCode(404);
    }
}
