package org.ecom.productcatalog.payment;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.Stripe;
import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.order.service.OrderService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

//@RestController
//@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class StripeController {

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    private final OrderService orderService;

    // Create PaymentIntent
    @PostMapping("/create-payment-intent")
    public ResponseEntity<?> createPaymentIntent(@RequestBody Map<String, Object> body)
            throws StripeException {

        Stripe.apiKey = stripeSecretKey;

        long amount = ((Number) body.get("amount")).longValue(); // amount in cents

        Map<String, Object> params = new HashMap<>();
        params.put("amount", amount);
        params.put("currency", "usd");
        params.put("payment_method_types", java.util.List.of("card"));

        PaymentIntent intent = PaymentIntent.create(params);

        return ResponseEntity.ok(Map.of(
                "clientSecret", intent.getClientSecret()
        ));
    }

    // Confirm order after successful payment from frontend
    @PostMapping("/confirm")
    public ResponseEntity<?> confirmPayment(
            Authentication authentication,
            @RequestBody Map<String, Object> body
    ) {
        String email = authentication.getName();
        String paymentId = (String) body.get("paymentId");

        var order = orderService.createOrder(email, paymentId);

        return ResponseEntity.ok(Map.of(
                "message", "Payment confirmed",
                "orderId", order.getId()
        ));
    }
}
