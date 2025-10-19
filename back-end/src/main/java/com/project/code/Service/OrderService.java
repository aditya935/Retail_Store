package com.project.code.Service;

import com.project.code.Model.*;
import com.project.code.Repo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class OrderService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private OrderDetailsRepository orderDetailsRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public void saveOrder(PlaceOrderRequestDTO placeOrderRequest) {
        // 1. Retrieve or Create the Customer
        Customer customer = customerRepository.findByEmail(placeOrderRequest.getCustomerEmail());
        if (customer == null) {
            customer = new Customer();
            customer.setName(placeOrderRequest.getCustomerName());
            customer.setEmail(placeOrderRequest.getCustomerEmail());
            customer.setPhone(placeOrderRequest.getCustomerPhone());
            customer = customerRepository.save(customer);
        }

        // 2. Retrieve the Store
        Store store = storeRepository.findById(placeOrderRequest.getStoreId())
                .orElseThrow(() -> new RuntimeException("Store not found with id: " + placeOrderRequest.getStoreId()));

        // 3. Create OrderDetails
        OrderDetails orderDetails = new OrderDetails();
        orderDetails.setCustomer(customer);
        orderDetails.setStore(store);
        orderDetails.setTotalPrice(placeOrderRequest.getTotalPrice());
        orderDetails.setDate(LocalDateTime.now());
        OrderDetails savedOrderDetails = orderDetailsRepository.save(orderDetails);

        // 4. Create and Save OrderItems
        for (PurchaseProductDTO productDTO : placeOrderRequest.getPurchaseProduct()) {
            Product product = productRepository.findById(productDTO.getId())
                    .orElseThrow(() -> new RuntimeException("Product not found with id: " + productDTO.getId()));

            Inventory inventory = inventoryRepository.findByProductIdAndStoreId(product.getId(), store.getId());
            if (inventory != null) {
                inventory.setStockLevel(inventory.getStockLevel() - productDTO.getQuantity());
                inventoryRepository.save(inventory);
            } else {
                throw new RuntimeException("Inventory not found for product id: " + product.getId() + " in store id: " + store.getId());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrderDetails);
            orderItem.setProduct(product);
            orderItem.setQuantity(productDTO.getQuantity());
            orderItem.setPrice(productDTO.getPrice());
            orderItemRepository.save(orderItem);
        }
    }
}
