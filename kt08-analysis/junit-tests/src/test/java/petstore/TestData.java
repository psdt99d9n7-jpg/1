package petstore;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

final class TestData {
    static final long MISSING_ID = 987654321987L;
    static final String MISSING_USER = "no_such_user_zz91";

    private TestData() {
    }

    static long newId() {
        return ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_000_000_000L);
    }

    static Map<String, Object> pet(long id, String name) {
        return Map.of("id", id, "name", name, "photoUrls", List.of(), "status", "available");
    }

    static Map<String, Object> order(long id) {
        return Map.of("id", id, "petId", 1, "quantity", 1, "status", "placed");
    }

    static Map<String, Object> user(long id, String firstName) {
        return Map.of("id", id, "username", username(id), "password", "p123", "firstName", firstName);
    }

    static String username(long id) {
        return "user" + id;
    }
}
