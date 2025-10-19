package com.project.code.Controller;

import com.project.code.Model.CombinedRequest;
import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.ServiceClass;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ServiceClass serviceClass;

    @PutMapping("/update")
    public String updateInventory(@RequestBody CombinedRequest combinedRequest) {
        if (serviceClass.ValidateProductId(combinedRequest.getProduct().getId())) {
            Inventory inventory = serviceClass.getInventoryId(combinedRequest.getInventory());
            if (inventory != null) {
                inventory.setStockLevel(combinedRequest.getInventory().getStockLevel());
                inventoryRepository.save(inventory);
                return "Inventory updated successfully";
            } else {
                return "No data available for this product";
            }
        }
        return "Invalid product";
    }

    @PostMapping("/save")
    public String saveInventory(@RequestBody Inventory inventory) {
        if (serviceClass.validateInventory(inventory)) {
            return "Inventory already exists";
        }
        inventoryRepository.save(inventory);
        return "Inventory saved successfully";
    }

    @GetMapping("/getall/{storeId}")
    public Map<String, Object> getAllProducts(@PathVariable long storeId) {
        Map<String, Object> response = new HashMap<>();
        response.put("products", productRepository.findProductsByStoreId(storeId));
        return response;
    }

    @GetMapping("/getproduct/{category}/{name}/{storeId}")
    public Map<String, Object> getProductName(@PathVariable String category, @PathVariable String name, @PathVariable long storeId) {
        Map<String, Object> response = new HashMap<>();
        if (category.equals("null") && name.equals("null")) {
            response.put("product", productRepository.findProductsByStoreId(storeId));
        } else if (category.equals("null")) {
            response.put("product", productRepository.findByNameLike(storeId, name));
        } else if (name.equals("null")) {
            response.put("product", productRepository.findByCategoryAndStoreId(storeId, category));
        } else {
            response.put("product", productRepository.findByNameAndCategory(storeId, name, category));
        }
        return response;
    }

    @GetMapping("/search/{name}/{storeId}")
    public Map<String, Object> searchProduct(@PathVariable String name, @PathVariable long storeId) {
        Map<String, Object> response = new HashMap<>();
        response.put("product", productRepository.findByNameLike(storeId, name));
        return response;
    }

    @DeleteMapping("/remove/{id}")
    public Map<String, Object> removeProduct(@PathVariable long id) {
        Map<String, Object> response = new HashMap<>();
        if (serviceClass.ValidateProductId(id)) {
            inventoryRepository.deleteByProductId(id);
            productRepository.deleteById(id);
            response.put("message", "Product deleted successfully");
        } else {
            response.put("message", "Product not found");
        }
        return response;
    }

    @GetMapping("/validate/{quantity}/{id}/{storeId}")
    public boolean validateQuantity(@PathVariable int quantity, @PathVariable long id, @PathVariable long storeId) {
        Inventory inventory = inventoryRepository.findByProductIdAndStoreId(id, storeId);
        return inventory != null && inventory.getStockLevel() >= quantity;
    }
}
