package petstore;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static io.restassured.RestAssured.given;

final class PetstoreClient {
    private static final String BASE_URL = "https://petstore.swagger.io/v2";
    private static final int ATTEMPTS = 8;
    private static final Path TIMES = Path.of("target", "response-times.txt");

    private PetstoreClient() {
    }

    static RequestSpecification api() {
        return given()
                .baseUri(BASE_URL)
                .filter((request, response, context) -> {
                    Response result = context.next(request, response);
                    saveTime(result.time());
                    return result;
                });
    }

    static RequestSpecification json(Object body) {
        return api().contentType(ContentType.JSON).body(body);
    }

    static Response await(Supplier<Response> request, int status) {
        return await(request, response -> response.statusCode() == status);
    }

    static Response await(Supplier<Response> request, Predicate<Response> ready) {
        Response response = request.get();
        for (int attempt = 1; attempt < ATTEMPTS && !ready.test(response); attempt++) {
            pause();
            response = request.get();
        }
        return response;
    }

    private static void pause() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static synchronized void saveTime(long millis) {
        try {
            Files.writeString(TIMES, millis + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
