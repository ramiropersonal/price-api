package com.prices;

import com.prices.dto.PriceResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PriceControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void test1_june14At10am_returnsBasePrice() {
        ResponseEntity<PriceResponse> response = query("2020-06-14T10:00:00");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().priceList()).isEqualTo(1);
        assertThat(response.getBody().price()).isEqualByComparingTo(new BigDecimal("35.50"));
    }

    @Test
    void test2_june14At16pm_returnsHigherPriorityPrice() {
        ResponseEntity<PriceResponse> response = query("2020-06-14T16:00:00");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().priceList()).isEqualTo(2);
        assertThat(response.getBody().price()).isEqualByComparingTo(new BigDecimal("25.45"));
    }

    @Test
    void test3_june14At21pm_returnsBasePrice() {
        ResponseEntity<PriceResponse> response = query("2020-06-14T21:00:00");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().priceList()).isEqualTo(1);
        assertThat(response.getBody().price()).isEqualByComparingTo(new BigDecimal("35.50"));
    }

    @Test
    void test4_june15At10am_returnsMorningPromotion() {
        ResponseEntity<PriceResponse> response = query("2020-06-15T10:00:00");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().priceList()).isEqualTo(3);
        assertThat(response.getBody().price()).isEqualByComparingTo(new BigDecimal("30.50"));
    }

    @Test
    void test5_june16At21pm_returnsPremiumPrice() {
        ResponseEntity<PriceResponse> response = query("2020-06-16T21:00:00");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().priceList()).isEqualTo(4);
        assertThat(response.getBody().price()).isEqualByComparingTo(new BigDecimal("38.95"));
    }

    @Test
    void test6_dateOutOfAllRanges_returns404() {
        ResponseEntity<PriceResponse> response = query("2019-01-01T00:00:00");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private ResponseEntity<PriceResponse> query(String date) {
        String url = "/prices?brandId=1&productId=35455&date=" + date;
        return restTemplate.getForEntity(url, PriceResponse.class);
    }
}
