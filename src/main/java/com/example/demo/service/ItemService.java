package com.example.demo.service;

import com.example.demo.exception.InvalidItemDataException;
import com.example.demo.exception.ItemNotFoundException;
import com.example.demo.model.Item;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ItemService {

    private List<Item> items = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong();

    public List<Item> getAllItems() {
        return items;
    }

    public Optional<Item> getItemById(Long id) {
        return items.stream()
                .filter(item -> id.equals(item.getId()))
                .findFirst();
    }

    public Item createItem(Item item) {
        item.setId(counter.incrementAndGet());
        items.add(item);
        return item;
    }

    //NOVOS
    public Optional<Item> updateItem(Long id, Item newItemData) {
        return getItemById(id).map(existingItem -> {
            existingItem.setName(newItemData.getName());
            existingItem.setDescription(newItemData.getDescription());
            return existingItem;
        });
    }

    public boolean deleteItem(Long id) {
        if (getItemById(id).isPresent()) {
            items.removeIf(item -> id.equals(item.getId()));
            return true;
        }
        return false;
    }

    public Item cloneItem(Long sourceId, String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new InvalidItemDataException("Clone name is mandatory");
        }
        Item source = getItemById(sourceId)
                .orElseThrow(() -> new ItemNotFoundException(sourceId));
        Item clone = new Item(null, newName.trim(), source.getDescription());
        return createItem(clone);
    }

    public Item updateDescription(Long id, String newDescription) {
        if (newDescription == null || newDescription.trim().isEmpty()) {
            throw new InvalidItemDataException("Description is mandatory");
        }
        Item existing = getItemById(id)
                .orElseThrow(() -> new ItemNotFoundException(id));
        existing.setDescription(newDescription.trim());
        return existing;
    }
}
