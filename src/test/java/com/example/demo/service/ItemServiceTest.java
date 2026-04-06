package com.example.demo.service;

import com.example.demo.exception.InvalidItemDataException;
import com.example.demo.exception.ItemNotFoundException;
import com.example.demo.model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ItemServiceTest {

    private ItemService itemService;

    // O metodo anotado com @BeforeEach roda antes de CADA teste
    @BeforeEach
    void setUp() {
        // Criamos uma nova instância do serviço para cada teste, garantindo isolamento
        itemService = new ItemService();
    }

    @Test
    void whenCreateItem_thenItemIsStoredAndIdIsAssigned() {
        // Cenário (Given)
        Item newItem = new Item(null, "Test Item", "Test Description");

        // Ação (When)
        Item savedItem = itemService.createItem(newItem);

        // Verificação (Then)
        assertNotNull(savedItem.getId(), "O ID não deveria ser nulo após salvar");
        assertEquals("Test Item", savedItem.getName());

        // Verifica se o item foi realmente armazenado
        Optional<Item> foundItem = itemService.getItemById(savedItem.getId());
        assertTrue(foundItem.isPresent(), "O item deveria ser encontrado pelo ID");
        assertEquals("Test Item", foundItem.get().getName());
    }

    @Test
    void whenGetItemByNonExistentId_thenReturnsEmptyOptional() {
        // Ação (When)
        Optional<Item> foundItem = itemService.getItemById(999L);

        // Verificação (Then)
        assertFalse(foundItem.isPresent(), "Nenhum item deveria ser encontrado para um ID inexistente");
    }

    @Test
    void givenItemsExist_whenGetAllItems_thenReturnsAllItems() {
        // Cenário (Given)
        itemService.createItem(new Item(null, "Item 1", "Desc 1"));
        itemService.createItem(new Item(null, "Item 2", "Desc 2"));

        // Ação (When)
        List<Item> allItems = itemService.getAllItems();

        // Verificação (Then)
        assertEquals(2, allItems.size(), "A lista deveria conter 2 itens");
    }

    // NOVOS

    // Em src/test/java/com/example/demo/service/ItemServiceTest.java

//... (imports e a classe de teste)

    @Test
    void whenUpdateItem_thatExists_thenItemIsUpdated() {
        // Cenário (Given)
        Item originalItem = itemService.createItem(new Item(null, "Original Name", "Original Desc"));
        Item updatedData = new Item(null, "Updated Name", "Updated Desc");

        // Ação (When)
        Optional<Item> result = itemService.updateItem(originalItem.getId(), updatedData);

        // Verificação (Then)
        assertTrue(result.isPresent(), "O item atualizado deveria ser retornado");
        assertEquals("Updated Name", result.get().getName());
        assertEquals(originalItem.getId(), result.get().getId(), "O ID não deve mudar na atualização");
    }

    @Test
    void whenDeleteItem_thatExists_thenItemIsRemoved() {
        // Cenário (Given)
        Item itemToDelete = itemService.createItem(new Item(null, "To Be Deleted", "Desc"));
        Long id = itemToDelete.getId();

        // Ação (When)
        boolean wasDeleted = itemService.deleteItem(id);

        // Verificação (Then)
        assertTrue(wasDeleted, "O método deveria retornar true para uma remoção bem-sucedida");
        assertFalse(itemService.getItemById(id).isPresent(), "O item não deveria mais ser encontrado após a remoção");
    }
    @Test
    void whenCloneItem_withValidData_thenNewItemIsCreated() {
        Item source = itemService.createItem(new Item(null, "Source", "Source Desc"));

        Item clone = itemService.cloneItem(source.getId(), "Clone Name");

        assertNotNull(clone.getId(), "O clone deve ter um novo ID");
        assertNotEquals(source.getId(), clone.getId(), "O clone deve ter um ID diferente do original");
        assertEquals("Clone Name", clone.getName());
        assertEquals("Source Desc", clone.getDescription());
    }

    @Test
    void whenCloneItem_withEmptyName_thenThrowsInvalidItemDataException() {
        Item source = itemService.createItem(new Item(null, "Source", "Source Desc"));

        InvalidItemDataException ex = assertThrows(
                InvalidItemDataException.class,
                () -> itemService.cloneItem(source.getId(), " ")
        );
        assertEquals("Clone name is mandatory", ex.getMessage());
    }

    @Test
    void whenCloneItem_withMissingSource_thenThrowsItemNotFoundException() {
        ItemNotFoundException ex = assertThrows(
                ItemNotFoundException.class,
                () -> itemService.cloneItem(999L, "Clone Name")
        );
        assertEquals("Item not found: 999", ex.getMessage());
    }

    @Test
    void whenUpdateDescription_withValidData_thenDescriptionIsUpdated() {
        Item item = itemService.createItem(new Item(null, "Item 1", "Old Desc"));

        Item updated = itemService.updateDescription(item.getId(), "New Desc");

        assertEquals("New Desc", updated.getDescription());
    }

    @Test
    void whenUpdateDescription_withEmptyDescription_thenThrowsInvalidItemDataException() {
        Item item = itemService.createItem(new Item(null, "Item 1", "Old Desc"));

        InvalidItemDataException ex = assertThrows(
                InvalidItemDataException.class,
                () -> itemService.updateDescription(item.getId(), "")
        );
        assertEquals("Description is mandatory", ex.getMessage());
    }

    @Test
    void whenUpdateDescription_withMissingItem_thenThrowsItemNotFoundException() {
        ItemNotFoundException ex = assertThrows(
                ItemNotFoundException.class,
                () -> itemService.updateDescription(999L, "New Desc")
        );
        assertEquals("Item not found: 999", ex.getMessage());
    }
}
