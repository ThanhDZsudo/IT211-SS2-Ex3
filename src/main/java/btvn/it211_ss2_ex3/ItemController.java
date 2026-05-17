package btvn.it211_ss2_ex3;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
// produces chỉ định API hỗ trợ cả JSON và XML dựa trên Accept header của Client
@RequestMapping(value = "/api/items", produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
public class ItemController {

    private List<Item> items = new ArrayList<>();
    private AtomicLong nextId = new AtomicLong(1);

    public ItemController() {
        // Thêm dữ liệu mẫu
        items.add(new Item(nextId.getAndIncrement(), "Bàn phím cơ", 50, 1500000));
        items.add(new Item(nextId.getAndIncrement(), "Chuột không dây", 120, 450000));
    }

    // 1. GET (by ID) - Trả về 200 OK hoặc 404 Not Found
    @GetMapping("/{id}")
    public ResponseEntity<Item> getItemById(@PathVariable Long id) {
        Optional<Item> item = items.stream().filter(i -> i.getId().equals(id)).findFirst();
        return item.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // 2. POST - Tạo mới, trả về 201 Created
    // Sử dụng consumes để chỉ định client cũng có thể gửi lên JSON hoặc XML
    @PostMapping(consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<Item> createItem(@RequestBody Item newItem) {
        newItem.setId(nextId.getAndIncrement());
        items.add(newItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(newItem);
    }

    // 3. PUT - Cập nhật, trả về 200 OK hoặc 404 Not Found
    @PutMapping(value = "/{id}", consumes = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public ResponseEntity<Item> updateItem(@PathVariable Long id, @RequestBody Item itemDetails) {
        Optional<Item> existingItem = items.stream().filter(i -> i.getId().equals(id)).findFirst();

        if (existingItem.isPresent()) {
            Item itemToUpdate = existingItem.get();
            itemToUpdate.setName(itemDetails.getName());
            itemToUpdate.setQuantity(itemDetails.getQuantity());
            itemToUpdate.setPrice(itemDetails.getPrice());
            return ResponseEntity.ok(itemToUpdate);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    // 4. DELETE - Xóa, trả về 204 No Content hoặc 404 Not Found
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        boolean isRemoved = items.removeIf(i -> i.getId().equals(id));
        if (isRemoved) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
