
package com.curbco.api.service;

import com.curbco.api.dto.CheckoutRequest;
import com.curbco.api.dto.OrderResponse;
import com.curbco.api.model.Address;
import com.curbco.api.model.Order;
import com.curbco.api.model.OrderItem;
import com.curbco.api.model.OrderStatus;
import com.curbco.api.model.Product;
import com.curbco.api.model.User;
import com.curbco.api.repository.AddressRepository;
import com.curbco.api.repository.OrderRepository;
import com.curbco.api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;

    @Transactional
    public Order createOrder(User user, CheckoutRequest request) {

        if (request == null || request.items() == null
                || request.items().isEmpty()) {
            throw bad("El carrito está vacío");
        }

        if (request.items().size() > 50) {
            throw bad("Demasiados productos en el carrito");
        }

        if (request.addressId() == null) {
            throw bad("Debes seleccionar una dirección de entrega");
        }

        Address address = addressRepository
                .findByIdAndUserId(request.addressId(), user.getId())
                .orElseThrow(() -> bad("La dirección seleccionada no es válida"));

        Order order = new Order();

        order.setUser(user);
        order.setReference("CURB-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16)
                .toUpperCase());

        // Copiar datos históricos de entrega
        order.setRecipientName(address.getRecipientName());
        order.setPhone(address.getPhone());
        order.setAddressLine(address.getAddressLine());
        order.setNeighborhood(address.getNeighborhood());
        order.setAdditionalInfo(address.getAdditionalInfo());
        order.setCity(address.getCity());
        order.setDepartment(address.getDepartment());
        order.setPostalCode(address.getPostalCode());

        long total = 0;

        for (CheckoutRequest.Item line : request.items()) {

            if (line.productId() == null
                    || line.quantity() < 1
                    || line.quantity() > 20) {
                throw bad("Cantidad inválida");
            }

            Product product = productRepository.findById(line.productId())
                    .orElseThrow(() ->
                            bad("El producto " + line.productId() + " no existe"));

            if (product.getPriceCents() == null
                    || product.getPriceCents() <= 0) {
                throw bad("El producto " + product.getTitle()
                        + " no tiene un precio válido");
            }

            OrderItem item = new OrderItem();

            item.setOrder(order);
            item.setProductId(product.getId());
            item.setTitle(product.getTitle());
            item.setImage(product.getImage());
            item.setUnitPriceCents(product.getPriceCents());
            item.setQuantity(line.quantity());

            order.getItems().add(item);

            total += product.getPriceCents() * line.quantity();
        }

        order.setTotalCents(total);

        return orderRepository.save(order);
    }

    @Transactional
    public Order getForUser(String reference, User user) {

        Order order = orderRepository.findByReference(reference)
                .orElseThrow(this::notFound);

        if (!order.getUser().getId().equals(user.getId())) {
            throw notFound();
        }

        return order;
    }

    @Transactional
    public OrderResponse getForUserResponse(String reference, User user) {
        Order order = getForUser(reference, user);
        return toResponseWithFallback(order);
    }

    private OrderResponse toResponseWithFallback(Order order) {

        Set<Long> productIds = order.getItems()
                .stream()
                .filter(item -> item.getImage() == null || item.getImage().isBlank())
                .map(OrderItem::getProductId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, String> fallbackImages = new HashMap<>();

        if (!productIds.isEmpty()) {
            productRepository.findAllById(productIds).forEach(product -> {
                if (product.getImage() != null && !product.getImage().isBlank()) {
                    fallbackImages.put(product.getId(), product.getImage());
                }
            });
        }

        return OrderResponse.from(order, fallbackImages);
    }

    @Transactional
    public List<OrderResponse> getAllForUser(User user) {

        return orderRepository
                .findAllByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponseWithFallback)
                .toList();
    }

    @Transactional
    public Order applyPaymentResult(
            String reference,
            User user,
            boolean approved
    ) {

        Order order = getForUser(reference, user);

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La orden ya fue procesada"
            );
        }

        order.setStatus(
                approved ? OrderStatus.PAID : OrderStatus.REJECTED
        );

        return order;
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Orden no encontrada"
        );
    }
}
