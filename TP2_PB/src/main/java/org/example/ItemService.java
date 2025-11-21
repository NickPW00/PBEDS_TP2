package org.example;

import java.util.*;

public class ItemService {

    private final Map<Integer, Item> banco = new HashMap<>();
    private int contador = 1;

    public List<Item> listar() {
        return new ArrayList<>(banco.values());
    }

    public Item buscar(int id) {
        return banco.get(id);
    }

    public Item criar(Item item) {
        item.setId(contador++);
        banco.put(item.getId(), item);
        return item;
    }

    public Item atualizar(int id, Item novo) {
        Item existente = banco.get(id);
        if (existente == null) return null;

        existente.setNome(novo.getNome());
        return existente;
    }

    public boolean deletar(int id) {
        return banco.remove(id) != null;
    }
}

