package petstore;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static petstore.PetstoreClient.api;
import static petstore.PetstoreClient.await;
import static petstore.PetstoreClient.json;

class PetTest {
    private long petId;

    @BeforeEach
    void createPet() {
        petId = TestData.newId();
        json(TestData.pet(petId, "rex")).post("/pet").then().statusCode(200);
        await(() -> api().get("/pet/{id}", petId), 200);
    }

    @AfterEach
    void removePet() {
        api().delete("/pet/{id}", petId);
    }

    @Test
    void addPet() {
        long id = TestData.newId();
        json(TestData.pet(id, "bim")).post("/pet").then().statusCode(200).body("name", equalTo("bim"));
        api().delete("/pet/{id}", id);
    }

    @Test
    void updatePet() {
        json(TestData.pet(petId, "max")).put("/pet").then().statusCode(200).body("name", equalTo("max"));
    }

    @Test
    void findByStatus() {
        api().queryParam("status", "available").get("/pet/findByStatus").then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("status", everyItem(equalTo("available")));
    }

    @Test
    void findByUnknownStatus() {
        api().queryParam("status", "zzz").get("/pet/findByStatus").then().statusCode(400);
    }

    @Test
    void getPet() {
        await(() -> api().get("/pet/{id}", petId), 200).then().statusCode(200).body("name", equalTo("rex"));
    }

    @Test
    void updatePetWithForm() {
        await(() -> api().formParam("name", "form").formParam("status", "sold").post("/pet/{id}", petId), 200)
                .then().statusCode(200);
        await(() -> api().get("/pet/{id}", petId), response -> "form".equals(response.path("name")))
                .then().body("name", equalTo("form")).body("status", equalTo("sold"));
    }

    @Test
    void updateMissingPetWithForm() {
        api().formParam("name", "x").post("/pet/{id}", TestData.MISSING_ID).then().statusCode(404);
    }

    @Test
    void deletePet() {
        await(() -> api().delete("/pet/{id}", petId), 200).then().statusCode(200);
        await(() -> api().get("/pet/{id}", petId), 404).then().statusCode(404);
    }

    @Test
    void uploadImage() {
        api().multiPart("file", "pet.png", new byte[]{1, 2, 3}).post("/pet/{id}/uploadImage", petId).then()
                .statusCode(200)
                .body("message", containsString("pet.png"));
    }

    @Test
    void uploadImageWithoutFile() {
        api().post("/pet/{id}/uploadImage", petId).then().statusCode(415);
    }
}
