package petstore;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static petstore.PetstoreClient.api;
import static petstore.PetstoreClient.await;
import static petstore.PetstoreClient.json;

public class PetTest {
    private final ThreadLocal<Long> petId = new ThreadLocal<>();

    @BeforeMethod
    public void createPet() {
        petId.set(TestData.newId());
        json(TestData.pet(petId.get(), "rex")).post("/pet").then().statusCode(200);
        await(() -> api().get("/pet/{id}", petId.get()), 200);
    }

    @AfterMethod(alwaysRun = true)
    public void removePet() {
        api().delete("/pet/{id}", petId.get());
    }

    @Test
    public void addPet() {
        long id = TestData.newId();
        json(TestData.pet(id, "bim")).post("/pet").then().statusCode(200).body("name", equalTo("bim"));
        api().delete("/pet/{id}", id);
    }

    @Test
    public void updatePet() {
        json(TestData.pet(petId.get(), "max")).put("/pet").then().statusCode(200).body("name", equalTo("max"));
    }

    @Test
    public void findByStatus() {
        api().queryParam("status", "available").get("/pet/findByStatus").then()
                .statusCode(200)
                .body("$", not(empty()))
                .body("status", everyItem(equalTo("available")));
    }

    @Test
    public void findByUnknownStatus() {
        api().queryParam("status", "zzz").get("/pet/findByStatus").then().statusCode(400);
    }

    @Test
    public void getPet() {
        await(() -> api().get("/pet/{id}", petId.get()), 200).then().statusCode(200).body("name", equalTo("rex"));
    }

    @Test
    public void updatePetWithForm() {
        await(() -> api().formParam("name", "form").formParam("status", "sold").post("/pet/{id}", petId.get()), 200)
                .then().statusCode(200);
        await(() -> api().get("/pet/{id}", petId.get()), response -> "form".equals(response.path("name")))
                .then().body("name", equalTo("form")).body("status", equalTo("sold"));
    }

    @Test
    public void updateMissingPetWithForm() {
        api().formParam("name", "x").post("/pet/{id}", TestData.MISSING_ID).then().statusCode(404);
    }

    @Test
    public void deletePet() {
        await(() -> api().delete("/pet/{id}", petId.get()), 200).then().statusCode(200);
        await(() -> api().get("/pet/{id}", petId.get()), 404).then().statusCode(404);
    }

    @Test
    public void uploadImage() {
        api().multiPart("file", "pet.png", new byte[]{1, 2, 3}).post("/pet/{id}/uploadImage", petId.get()).then()
                .statusCode(200)
                .body("message", containsString("pet.png"));
    }

    @Test
    public void uploadImageWithoutFile() {
        api().post("/pet/{id}/uploadImage", petId.get()).then().statusCode(415);
    }
}
