package petstore;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PetstoreTest {
    static List<Long> times = new ArrayList<>();

    @AfterAll
    static void report() {
        System.out.println("REQUESTS=" + times.size() + " AVG_MS=" + times.stream().mapToLong(x -> x).average().orElse(0));
    }

    @Test
    void addPet() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"name\":\"rex\",\"photoUrls\":[],\"status\":\"available\"}").when().post("https://petstore.swagger.io/v2/pet").then().extract().response();
        times.add(c.time());
        assertEquals(200, c.statusCode());
        assertEquals("rex", c.jsonPath().getString("name"));
    }

    @Test
    void addPetBadJson() throws Exception {
        Response r = given().contentType("application/json").body("oops").when().post("https://petstore.swagger.io/v2/pet").then().extract().response();
        times.add(r.time());
        assertEquals(400, r.statusCode());
    }

    @Test
    void updatePet() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"name\":\"rex\",\"photoUrls\":[],\"status\":\"available\"}").when().post("https://petstore.swagger.io/v2/pet").then().extract().response();
        times.add(c.time());
        Response r = given().contentType("application/json").body("{\"id\":" + a + ",\"name\":\"max\",\"photoUrls\":[],\"status\":\"available\"}").when().put("https://petstore.swagger.io/v2/pet").then().extract().response();
        times.add(r.time());
        assertEquals(200, r.statusCode());
        assertEquals("max", r.jsonPath().getString("name"));
    }

    @Test
    void updatePetBadId() throws Exception {
        Response r = given().contentType("application/json").body("{\"id\":\"abc\"}").when().put("https://petstore.swagger.io/v2/pet").then().extract().response();
        times.add(r.time());
        assertEquals(400, r.statusCode());
    }

    @Test
    void findByStatus() throws Exception {
        Response r = given().when().get("https://petstore.swagger.io/v2/pet/findByStatus?status=available").then().extract().response();
        times.add(r.time());
        assertEquals(200, r.statusCode());
        assertFalse(r.jsonPath().getList("$").isEmpty());
    }

    @Test
    void findByBadStatus() throws Exception {
        Response r = given().when().get("https://petstore.swagger.io/v2/pet/findByStatus?status=zzz").then().extract().response();
        times.add(r.time());
        assertEquals(400, r.statusCode());
    }

    @Test
    void getPet() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"name\":\"rex\",\"photoUrls\":[],\"status\":\"available\"}").when().post("https://petstore.swagger.io/v2/pet").then().extract().response();
        times.add(c.time());
        Response r = null;
        for (int i = 0; i < 8; i++) {
            r = given().when().get("https://petstore.swagger.io/v2/pet/" + a + "").then().extract().response();
            times.add(r.time());
            if (r.statusCode() == 200) {
                break;
            } else {
                Thread.sleep(1000);
            }
        }
        assertEquals(200, r.statusCode());
        assertEquals("rex", r.jsonPath().getString("name"));
    }

    @Test
    void getMissingPet() throws Exception {
        Response r = given().when().get("https://petstore.swagger.io/v2/pet/987654321987").then().extract().response();
        times.add(r.time());
        assertEquals(404, r.statusCode());
    }

    @Test
    void updatePetForm() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"name\":\"rex\",\"photoUrls\":[],\"status\":\"available\"}").when().post("https://petstore.swagger.io/v2/pet").then().extract().response();
        times.add(c.time());
        Response r = null;
        for (int i = 0; i < 8; i++) {
            r = given().when().get("https://petstore.swagger.io/v2/pet/" + a + "").then().extract().response();
            times.add(r.time());
            if (r.statusCode() == 200) {
                break;
            } else {
                Thread.sleep(1000);
            }
        }
        Response b = given().contentType("application/x-www-form-urlencoded").body("name=form&status=sold").when().post("https://petstore.swagger.io/v2/pet/" + a + "").then().extract().response();
        times.add(b.time());
        assertEquals(200, b.statusCode());
    }

    @Test
    void updateMissingPetForm() throws Exception {
        Response r = given().contentType("application/x-www-form-urlencoded").body("name=x").when().post("https://petstore.swagger.io/v2/pet/987654321987").then().extract().response();
        times.add(r.time());
        assertEquals(404, r.statusCode());
    }

    @Test
    void deletePet() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"name\":\"rex\",\"photoUrls\":[],\"status\":\"available\"}").when().post("https://petstore.swagger.io/v2/pet").then().extract().response();
        times.add(c.time());
        Response r = null;
        for (int i = 0; i < 8; i++) {
            r = given().when().get("https://petstore.swagger.io/v2/pet/" + a + "").then().extract().response();
            times.add(r.time());
            if (r.statusCode() == 200) {
                break;
            } else {
                Thread.sleep(1000);
            }
        }
        Response b = given().when().delete("https://petstore.swagger.io/v2/pet/" + a + "").then().extract().response();
        times.add(b.time());
        assertEquals(200, b.statusCode());
    }

    @Test
    void deleteMissingPet() throws Exception {
        Response r = given().when().delete("https://petstore.swagger.io/v2/pet/987654321987").then().extract().response();
        times.add(r.time());
        assertEquals(404, r.statusCode());
    }

    @Test
    void uploadImage() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"name\":\"rex\",\"photoUrls\":[],\"status\":\"available\"}").when().post("https://petstore.swagger.io/v2/pet").then().extract().response();
        times.add(c.time());
        Response r = given().multiPart("file", "pet.png", new byte[]{1, 2, 3}).when().post("https://petstore.swagger.io/v2/pet/" + a + "/uploadImage").then().extract().response();
        times.add(r.time());
        assertEquals(200, r.statusCode());
    }

    @Test
    void uploadWithoutFile() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"name\":\"rex\",\"photoUrls\":[],\"status\":\"available\"}").when().post("https://petstore.swagger.io/v2/pet").then().extract().response();
        times.add(c.time());
        Response r = given().when().post("https://petstore.swagger.io/v2/pet/" + a + "/uploadImage").then().extract().response();
        times.add(r.time());
        assertEquals(415, r.statusCode());
    }

    @Test
    void inventory() throws Exception {
        Response r = given().when().get("https://petstore.swagger.io/v2/store/inventory").then().extract().response();
        times.add(r.time());
        assertEquals(200, r.statusCode());
    }

    @Test
    void inventoryWrongMethod() throws Exception {
        Response r = given().when().post("https://petstore.swagger.io/v2/store/inventory").then().extract().response();
        times.add(r.time());
        assertEquals(405, r.statusCode());
    }

    @Test
    void createOrder() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"petId\":1,\"quantity\":1,\"status\":\"placed\"}").when().post("https://petstore.swagger.io/v2/store/order").then().extract().response();
        times.add(c.time());
        assertEquals(200, c.statusCode());
        assertEquals("placed", c.jsonPath().getString("status"));
    }

    @Test
    void createOrderBadId() throws Exception {
        Response r = given().contentType("application/json").body("{\"id\":\"abc\"}").when().post("https://petstore.swagger.io/v2/store/order").then().extract().response();
        times.add(r.time());
        assertEquals(400, r.statusCode());
    }

    @Test
    void getOrder() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"petId\":1,\"quantity\":1,\"status\":\"placed\"}").when().post("https://petstore.swagger.io/v2/store/order").then().extract().response();
        times.add(c.time());
        Response r = null;
        for (int i = 0; i < 8; i++) {
            r = given().when().get("https://petstore.swagger.io/v2/store/order/" + a + "").then().extract().response();
            times.add(r.time());
            if (r.statusCode() == 200) {
                break;
            } else {
                Thread.sleep(1000);
            }
        }
        assertEquals(200, r.statusCode());
    }

    @Test
    void getMissingOrder() throws Exception {
        Response r = given().when().get("https://petstore.swagger.io/v2/store/order/987654321987").then().extract().response();
        times.add(r.time());
        assertEquals(404, r.statusCode());
    }

    @Test
    void deleteOrder() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"petId\":1,\"quantity\":1,\"status\":\"placed\"}").when().post("https://petstore.swagger.io/v2/store/order").then().extract().response();
        times.add(c.time());
        Response r = null;
        for (int i = 0; i < 8; i++) {
            r = given().when().get("https://petstore.swagger.io/v2/store/order/" + a + "").then().extract().response();
            times.add(r.time());
            if (r.statusCode() == 200) {
                break;
            } else {
                Thread.sleep(1000);
            }
        }
        Response b = given().when().delete("https://petstore.swagger.io/v2/store/order/" + a + "").then().extract().response();
        times.add(b.time());
        assertEquals(200, b.statusCode());
    }

    @Test
    void deleteMissingOrder() throws Exception {
        Response r = given().when().delete("https://petstore.swagger.io/v2/store/order/987654321987").then().extract().response();
        times.add(r.time());
        assertEquals(404, r.statusCode());
    }

    @Test
    void createUser() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"username\":\"u" + a + "\",\"password\":\"p123\",\"firstName\":\"Ivan\"}").when().post("https://petstore.swagger.io/v2/user").then().extract().response();
        times.add(c.time());
        assertEquals(200, c.statusCode());
    }

    @Test
    void createUserBadJson() throws Exception {
        Response r = given().contentType("application/json").body("oops").when().post("https://petstore.swagger.io/v2/user").then().extract().response();
        times.add(r.time());
        assertEquals(400, r.statusCode());
    }

    @Test
    void createWithArray() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("[" + "{\"id\":" + a + ",\"username\":\"u" + a + "\",\"password\":\"p123\",\"firstName\":\"Ivan\"}" + "]").when().post("https://petstore.swagger.io/v2/user/createWithArray").then().extract().response();
        times.add(c.time());
        assertEquals(200, c.statusCode());
        Response r = null;
        for (int i = 0; i < 8; i++) {
            r = given().when().get("https://petstore.swagger.io/v2/user/u" + a + "").then().extract().response();
            times.add(r.time());
            if (r.statusCode() == 200) {
                break;
            } else {
                Thread.sleep(1000);
            }
        }
        assertEquals(200, r.statusCode());
    }

    @Test
    void createWithList() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("[" + "{\"id\":" + a + ",\"username\":\"u" + a + "\",\"password\":\"p123\",\"firstName\":\"Ivan\"}" + "]").when().post("https://petstore.swagger.io/v2/user/createWithList").then().extract().response();
        times.add(c.time());
        assertEquals(200, c.statusCode());
        Response r = null;
        for (int i = 0; i < 8; i++) {
            r = given().when().get("https://petstore.swagger.io/v2/user/u" + a + "").then().extract().response();
            times.add(r.time());
            if (r.statusCode() == 200) {
                break;
            } else {
                Thread.sleep(1000);
            }
        }
        assertEquals(200, r.statusCode());
    }

    @Test
    void createWithArrayNotArray() throws Exception {
        Response r = given().contentType("application/json").body("{\"a\":1}").when().post("https://petstore.swagger.io/v2/user/createWithArray").then().extract().response();
        times.add(r.time());
        assertEquals(400, r.statusCode());
    }

    @Test
    void createWithListBadJson() throws Exception {
        Response r = given().contentType("application/json").body("oops").when().post("https://petstore.swagger.io/v2/user/createWithList").then().extract().response();
        times.add(r.time());
        assertEquals(400, r.statusCode());
    }

    @Test
    void login() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"username\":\"u" + a + "\",\"password\":\"p123\",\"firstName\":\"Ivan\"}").when().post("https://petstore.swagger.io/v2/user").then().extract().response();
        times.add(c.time());
        Response r = given().when().get("https://petstore.swagger.io/v2/user/login?username=u" + a + "&password=p123").then().extract().response();
        times.add(r.time());
        assertEquals(200, r.statusCode());
    }

    @Test
    void loginWrongPassword() throws Exception {
        Response r = given().when().get("https://petstore.swagger.io/v2/user/login?username=no_such_user&password=bad").then().extract().response();
        times.add(r.time());
        assertEquals(400, r.statusCode());
    }

    @Test
    void logout() throws Exception {
        Response r = given().when().get("https://petstore.swagger.io/v2/user/logout").then().extract().response();
        times.add(r.time());
        assertEquals(200, r.statusCode());
    }

    @Test
    void logoutWrongMethod() throws Exception {
        Response r = given().when().post("https://petstore.swagger.io/v2/user/logout").then().extract().response();
        times.add(r.time());
        assertEquals(405, r.statusCode());
    }

    @Test
    void getUser() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"username\":\"u" + a + "\",\"password\":\"p123\",\"firstName\":\"Ivan\"}").when().post("https://petstore.swagger.io/v2/user").then().extract().response();
        times.add(c.time());
        Response r = null;
        for (int i = 0; i < 8; i++) {
            r = given().when().get("https://petstore.swagger.io/v2/user/u" + a + "").then().extract().response();
            times.add(r.time());
            if (r.statusCode() == 200) {
                break;
            } else {
                Thread.sleep(1000);
            }
        }
        assertEquals(200, r.statusCode());
    }

    @Test
    void getMissingUser() throws Exception {
        Response r = given().when().get("https://petstore.swagger.io/v2/user/no_such_user_zz91").then().extract().response();
        times.add(r.time());
        assertEquals(404, r.statusCode());
    }

    @Test
    void updateUser() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"username\":\"u" + a + "\",\"password\":\"p123\",\"firstName\":\"Ivan\"}").when().post("https://petstore.swagger.io/v2/user").then().extract().response();
        times.add(c.time());
        Response r = given().contentType("application/json").body("{\"id\":" + a + ",\"username\":\"u" + a + "\",\"password\":\"p123\",\"firstName\":\"Petr\"}").when().put("https://petstore.swagger.io/v2/user/u" + a + "").then().extract().response();
        times.add(r.time());
        assertEquals(200, r.statusCode());
    }

    @Test
    void updateUserBadId() throws Exception {
        Response r = given().contentType("application/json").body("{\"id\":\"abc\"}").when().put("https://petstore.swagger.io/v2/user/no_such_user_zz91").then().extract().response();
        times.add(r.time());
        assertEquals(400, r.statusCode());
    }

    @Test
    void deleteUser() throws Exception {
        long a = System.nanoTime();
        Response c = given().contentType("application/json").body("{\"id\":" + a + ",\"username\":\"u" + a + "\",\"password\":\"p123\",\"firstName\":\"Ivan\"}").when().post("https://petstore.swagger.io/v2/user").then().extract().response();
        times.add(c.time());
        Response r = null;
        for (int i = 0; i < 8; i++) {
            r = given().when().get("https://petstore.swagger.io/v2/user/u" + a + "").then().extract().response();
            times.add(r.time());
            if (r.statusCode() == 200) {
                break;
            } else {
                Thread.sleep(1000);
            }
        }
        Response b = given().when().delete("https://petstore.swagger.io/v2/user/u" + a + "").then().extract().response();
        times.add(b.time());
        assertEquals(200, b.statusCode());
    }

    @Test
    void deleteMissingUser() throws Exception {
        Response r = given().when().delete("https://petstore.swagger.io/v2/user/no_such_user_zz91").then().extract().response();
        times.add(r.time());
        assertEquals(404, r.statusCode());
    }
}
