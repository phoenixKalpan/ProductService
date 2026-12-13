package org.phoenix13.productservice25.client.fakestore;

import org.phoenix13.productservice25.exception.ExternalServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
@ConditionalOnProperty(name = "product.source", havingValue = "fakestore")
public class FakeStoreClient {

    private final RestClient restClient;

    public FakeStoreClient(RestClient.Builder builder, @Value("${fakestore.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public Optional<FakeStoreProductDTO> getProduct(long id) {
        // Fake Store returns 200 with an empty body for unknown ids, hence Optional.
        return call(() -> Optional.ofNullable(
                restClient.get().uri("/products/{id}", id).retrieve().body(FakeStoreProductDTO.class)));
    }

    public List<FakeStoreProductDTO> getProducts() {
        FakeStoreProductDTO[] products = call(() ->
                restClient.get().uri("/products").retrieve().body(FakeStoreProductDTO[].class));
        return products == null ? List.of() : Arrays.asList(products);
    }

    public FakeStoreProductDTO createProduct(FakeStoreProductDTO product) {
        return call(() -> restClient.post().uri("/products").body(product).retrieve().body(FakeStoreProductDTO.class));
    }

    public FakeStoreProductDTO updateProduct(long id, FakeStoreProductDTO product) {
        return call(() -> restClient.put().uri("/products/{id}", id).body(product).retrieve()
                .body(FakeStoreProductDTO.class));
    }

    public void deleteProduct(long id) {
        call(() -> restClient.delete().uri("/products/{id}", id).retrieve().toBodilessEntity());
    }

    private static <T> T call(java.util.function.Supplier<T> request) {
        try {
            return request.get();
        } catch (RestClientException e) {
            throw new ExternalServiceException("Fake Store API call failed", e);
        }
    }
}
