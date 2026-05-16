package com.faure.invoicing.catalog;

import com.faure.invoicing.domain.CatalogUnavailableException;
import com.faure.invoicing.domain.ProductType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class DefaultCatalogClientTest {

    private MockRestServiceServer server;
    private DefaultCatalogClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:0");
        server = MockRestServiceServer.bindTo(builder).build();
        CatalogApi api = HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(builder.build()))
                .build()
                .createClient(CatalogApi.class);
        client = new DefaultCatalogClient(api);
    }

    @Test
    void findAllReturnsMappedDomainProducts() {
        server.expect(requestTo("http://localhost:0/products"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        [
                          {"id":1,"label":"Water","type":"FOOD","imported":false,"netPrice":1.20},
                          {"id":2,"label":"Book","type":"BOOK","imported":false,"netPrice":9.50}
                        ]
                        """, MediaType.APPLICATION_JSON));

        var products = client.findAll();

        assertThat(products).hasSize(2);
        assertThat(products.getFirst().type()).isEqualTo(ProductType.FOOD);
        assertThat(products.get(1).netPrice().amount()).isEqualByComparingTo("9.50");
        server.verify();
    }

    @Test
    void findByIdReturnsTheProduct() {
        server.expect(requestTo("http://localhost:0/products/2"))
                .andRespond(withSuccess("""
                        {"id":2,"label":"Book","type":"BOOK","imported":false,"netPrice":9.50}
                        """, MediaType.APPLICATION_JSON));

        var product = client.findById(2);

        assertThat(product).isPresent();
        assertThat(product.get().label()).isEqualTo("Book");
    }

    @Test
    void findByIdReturnsEmptyOn404() {
        server.expect(requestTo("http://localhost:0/products/999"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(client.findById(999)).isEmpty();
    }

    @Test
    void findAllWrapsServerErrorAsCatalogUnavailable() {
        server.expect(requestTo("http://localhost:0/products"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.findAll())
                .isInstanceOf(CatalogUnavailableException.class);
    }
}
