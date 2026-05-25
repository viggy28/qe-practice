package com.practice.solved.domain;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService")
class OrderServiceTest {

    @Mock PaymentGateway gateway;
    @Mock Clock clock;
    @InjectMocks OrderService service;

    @BeforeEach
    void stubClock() {
        // Clock is called by the service; give it something to return.
        when(clock.instant()).thenReturn(Instant.parse("2026-01-01T00:00:00Z"));
    }

    @Test
    @DisplayName("Returns receipt when gateway succeeds on first attempt")
    void succeedsOnFirstAttempt() {
        when(gateway.charge("cust-1", 49.99))
            .thenReturn(new Receipt("ok-123"));

        Receipt r = service.placeOrder("cust-1", 49.99);

        assertThat(r.id()).isEqualTo("ok-123");
        verify(gateway, times(1)).charge("cust-1", 49.99);
    }

    @Test
    @DisplayName("Retries on transient failure then succeeds")
    void retriesThenSucceeds() {
        when(gateway.charge(anyString(), anyDouble()))
            .thenThrow(new TransientException("timeout"))
            .thenThrow(new TransientException("timeout"))
            .thenReturn(new Receipt("ok-123"));

        Receipt r = service.placeOrder("cust-1", 49.99);

        assertThat(r.id()).isEqualTo("ok-123");
        verify(gateway, times(3)).charge("cust-1", 49.99);
    }

    @Test
    @DisplayName("Gives up after max retries and wraps cause")
    void givesUpAfterMaxRetries() {
        TransientException cause = new TransientException("timeout");
        when(gateway.charge(anyString(), anyDouble())).thenThrow(cause);

        assertThatThrownBy(() -> service.placeOrder("cust-1", 49.99))
            .isInstanceOf(OrderFailedException.class)
            .hasMessageContaining("3 attempts")
            .hasCause(cause);

        verify(gateway, times(3)).charge(anyString(), anyDouble());
    }

    @Test
    @DisplayName("Captures exact arguments passed to gateway")
    void capturesArguments() {
        when(gateway.charge(anyString(), anyDouble()))
            .thenReturn(new Receipt("ok-1"));

        service.placeOrder("cust-42", 199.95);

        ArgumentCaptor<String> customer = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Double> amount = ArgumentCaptor.forClass(Double.class);
        verify(gateway).charge(customer.capture(), amount.capture());

        assertThat(customer.getValue()).isEqualTo("cust-42");
        assertThat(amount.getValue()).isEqualTo(199.95);
    }
}
